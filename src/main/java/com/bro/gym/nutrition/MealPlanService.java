package com.bro.gym.nutrition;

import com.bro.gym.user.GymUser;
import com.bro.gym.user.GymUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

interface FoodItemRepository extends JpaRepository<FoodItem, Long> {
}

interface MealPlanRepository extends JpaRepository<MealPlan, Long> {
}

@Service
@RequiredArgsConstructor
public class MealPlanService {

    private final FoodItemRepository foodItemRepository;
    private final MealPlanRepository mealPlanRepository;
    private final GymUserRepository gymUserRepository;

    public record ShoppingEntry(String foodName, String category, double totalGrams) {
    }

    @Transactional
    public MealPlanResponse generateDraftPlan(Long userId, Integer targetKcal, Double targetProteinGrams) {
        return generateDraftPlan(userId, targetKcal, targetProteinGrams, Set.of());
    }

    @Transactional
    public MealPlanResponse generateDraftPlan(
            Long userId,
            Integer targetKcal,
            Double targetProteinGrams,
            Set<DietaryTag> excludedTags
    ) {
        GymUser user = null;
        if (userId != null) {
            user = gymUserRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException("GymUser not found: " + userId));
        }

        int resolvedTargetKcal = (targetKcal != null && targetKcal > 0)
                ? targetKcal
                : (user != null && user.getTargetKcal() != null && user.getTargetKcal() > 0)
                ? user.getTargetKcal()
                : 2200;

        Set<DietaryTag> excluded = excludedTags != null ? excludedTags : Set.of();

        List<FoodItem> foods = foodItemRepository.findAll().stream()
                .filter(food -> isFoodAllowed(food, excluded))
                .toList();

        if (foods.isEmpty()) {
            throw new IllegalStateException(
                    "No matching FoodItem entries available after applying exclusions: " + excluded
            );
        }

        double desiredProtein = (targetProteinGrams != null && targetProteinGrams > 0)
                ? targetProteinGrams
                : (user != null && user.getTargetProteinGrams() != null && user.getTargetProteinGrams() > 0)
                ? user.getTargetProteinGrams()
                : Math.round(resolvedTargetKcal / 15.0);

        List<FoodItem> proteinFoods = foods.stream()
                .filter(f -> "PROTEIN".equalsIgnoreCase(f.getCategory()))
                .toList();

        List<FoodItem> otherFoods = foods.stream()
                .filter(f -> !"PROTEIN".equalsIgnoreCase(f.getCategory()))
                .toList();

        MealPlan plan = MealPlan.builder()
                .user(user)
                .planDate(LocalDate.now())
                .targetKcal(resolvedTargetKcal)
                .status(MealPlanStatus.DRAFT)
                .build();

        String[] slots = {"BREAKFAST", "LUNCH", "DINNER", "SNACK"};
        int slotIndex = 0;
        double spentKcalFromProtein = 0.0;

        if (!proteinFoods.isEmpty()) {
            double proteinPerSource = desiredProtein / proteinFoods.size();
            for (FoodItem food : proteinFoods) {
                double grams = food.getProteinPer100g() > 0
                        ? (proteinPerSource / food.getProteinPer100g()) * 100.0
                        : 100.0;
                grams = roundTo10g(Math.max(20.0, grams));

                plan.addItem(MealPlanItem.builder()
                        .foodItem(food)
                        .mealSlot(slots[slotIndex++ % slots.length])
                        .grams(grams)
                        .build());

                spentKcalFromProtein += (grams / 100.0) * food.getKcalPer100g();
            }
        }

        List<FoodItem> fillerPool = !otherFoods.isEmpty() ? otherFoods : new ArrayList<>(foods);
        double remainingKcal = Math.max(0.0, resolvedTargetKcal - spentKcalFromProtein);
        double kcalPerFiller = remainingKcal / fillerPool.size();

        for (FoodItem food : fillerPool) {
            double grams = food.getKcalPer100g() > 0
                    ? (kcalPerFiller / food.getKcalPer100g()) * 100.0
                    : 100.0;
            grams = roundTo10g(Math.max(10.0, grams));

            plan.addItem(MealPlanItem.builder()
                    .foodItem(food)
                    .mealSlot(slots[slotIndex++ % slots.length])
                    .grams(grams)
                    .build());
        }

        plan.recalculateTotals();
        MealPlan saved = mealPlanRepository.save(plan);
        return MealPlanResponse.from(saved);
    }

    private boolean isFoodAllowed(FoodItem food, Set<DietaryTag> excluded) {
        if (excluded.isEmpty()) {
            return true;
        }
        Set<DietaryTag> tags = food.getDietaryTags() != null ? food.getDietaryTags() : Set.of();
        if (!Collections.disjoint(tags, excluded)) {
            return false;
        }
        if (excluded.contains(DietaryTag.DAIRY) && "DAIRY".equalsIgnoreCase(food.getCategory())) {
            return false;
        }
        return true;
    }

    private double roundTo10g(double grams) {
        return Math.round(grams / 10.0) * 10.0;
    }

    @Transactional
    public MealPlanResponse confirmPlan(Long mealPlanId) {
        MealPlan plan = mealPlanRepository.findById(mealPlanId)
                .orElseThrow(() -> new IllegalArgumentException("MealPlan not found: " + mealPlanId));
        plan.setStatus(MealPlanStatus.CONFIRMED);
        MealPlan saved = mealPlanRepository.save(plan);
        return MealPlanResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<ShoppingEntry> buildShoppingList(Long mealPlanId, ShoppingPeriod period) {
        MealPlan plan = mealPlanRepository.findById(mealPlanId)
                .orElseThrow(() -> new IllegalArgumentException("MealPlan not found: " + mealPlanId));

        if (plan.getStatus() != MealPlanStatus.CONFIRMED) {
            throw new IllegalStateException("Confirm the meal plan before generating a shopping list");
        }

        Map<Long, ShoppingEntry> aggregated = new LinkedHashMap<>();
        int multiplier = period.days();

        for (MealPlanItem item : plan.getItems()) {
            FoodItem food = item.getFoodItem();
            double totalGrams = item.getGrams() * multiplier;

            aggregated.compute(food.getId(), (id, existing) -> {
                if (existing == null) {
                    return new ShoppingEntry(food.getName(), food.getCategory(), totalGrams);
                }
                return new ShoppingEntry(food.getName(), food.getCategory(), existing.totalGrams() + totalGrams);
            });
        }

        return List.copyOf(aggregated.values());
    }
}