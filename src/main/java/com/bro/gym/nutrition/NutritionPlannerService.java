package com.bro.gym.nutrition;

import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class NutritionPlannerService {

    private final List<MealOption> catalog = List.of(
            new MealOption("b1", "Овсянка на воде с ягодами и льняным семенем", MealSlot.BREAKFAST, 420, 14, 11, 66, Set.of()),
            new MealOption("b2", "Омлет из 3 яиц с цельнозерновым тостом и зеленью", MealSlot.BREAKFAST, 440, 26, 22, 32, Set.of(DietaryTag.EGGS, DietaryTag.GLUTEN)),
            new MealOption("b3", "Творог 5% с бананом и орехами", MealSlot.BREAKFAST, 460, 32, 16, 45, Set.of(DietaryTag.DAIRY, DietaryTag.NUTS)),

            new MealOption("l1", "Куриное филе, гречка и овощной салат с оливковым маслом", MealSlot.LUNCH, 620, 52, 16, 65, Set.of(DietaryTag.POULTRY)),
            new MealOption("l2", "Запечённый лосось, рис басмати и брокколи", MealSlot.LUNCH, 660, 46, 24, 62, Set.of(DietaryTag.FISH)),
            new MealOption("l3", "Постная говядина, картофель и тушёные овощи", MealSlot.LUNCH, 640, 48, 20, 64, Set.of(DietaryTag.BEEF)),
            new MealOption("l4", "Свиная вырезка на гриле с булгуром и фасолью", MealSlot.LUNCH, 650, 47, 22, 63, Set.of(DietaryTag.PORK, DietaryTag.GLUTEN)),

            new MealOption("d1", "Индейка, киноа и стручковая фасоль", MealSlot.DINNER, 560, 48, 14, 56, Set.of(DietaryTag.POULTRY)),
            new MealOption("d2", "Белая рыба (треска/минтай), батат и салат", MealSlot.DINNER, 510, 44, 10, 58, Set.of(DietaryTag.FISH)),
            new MealOption("d3", "Тофу с овощами и рисовой лапшой", MealSlot.DINNER, 530, 28, 16, 66, Set.of(DietaryTag.SOY)),

            new MealOption("s1", "Греческий йогурт без добавок и яблоко", MealSlot.SNACK, 240, 18, 4, 30, Set.of(DietaryTag.DAIRY)),
            new MealOption("s2", "Тунец в собственном соку с хлебцами и огурцом", MealSlot.SNACK, 230, 30, 4, 18, Set.of(DietaryTag.FISH, DietaryTag.GLUTEN)),
            new MealOption("s3", "Горсть миндаля и протеиновый батончик без молочного", MealSlot.SNACK, 310, 22, 15, 22, Set.of(DietaryTag.NUTS))
    );

    public NutritionTargetResponse calculateTarget(GoalCalculationRequest req) {
        double baseBmr = (10.0 * req.weightKg()) + (6.25 * req.heightCm()) - (5.0 * req.age());
        double bmr = req.sex() == BiologicalSex.FEMALE ? baseBmr - 161.0 : baseBmr + 5.0;

        double mult = req.activityLevel() != null ? req.activityLevel().multiplier() : ActivityLevel.MODERATE.multiplier();
        double tdee = bmr * mult;

        GoalType goal = req.goalType() != null ? req.goalType() : GoalType.RECOMP;
        double targetCaloriesDouble;
        double proteinPerKg;
        double fatPerKg;
        String note;

        switch (goal) {
            case CUT -> {
                targetCaloriesDouble = tdee * 0.82;
                proteinPerKg = 2.0;
                fatPerKg = 0.8;
                note = "Умеренный дефицит ~18% и повышенный белок для сохранения мышечной массы при похудении.";
            }
            case BULK -> {
                targetCaloriesDouble = tdee * 1.12;
                proteinPerKg = 1.9;
                fatPerKg = 0.9;
                note = "Профицит ~12% и достаточный белок/углеводы для набора массы.";
            }
            case RECOMP -> {
                targetCaloriesDouble = tdee * 0.96;
                proteinPerKg = 2.1;
                fatPerKg = 0.85;
                note = "Около уровня поддержания с высоким белком для рекомпозиции тела.";
            }
            default -> throw new IllegalStateException("Unexpected goal: " + goal);
        }

        int targetCalories = (int) Math.round(targetCaloriesDouble);
        int proteinGrams = (int) Math.round(req.weightKg() * proteinPerKg);
        int fatGrams = (int) Math.round(req.weightKg() * fatPerKg);
        int remainingKcal = Math.max(0, targetCalories - (proteinGrams * 4) - (fatGrams * 9));
        int carbsGrams = (int) Math.round(remainingKcal / 4.0);

        return new NutritionTargetResponse(
                goal,
                (int) Math.round(bmr),
                (int) Math.round(tdee),
                targetCalories,
                proteinGrams,
                fatGrams,
                carbsGrams,
                note
        );
    }

    public GeneratedMenuResponse generateMenu(MenuGenerateRequest request) {
        Set<DietaryTag> excluded = request.excludedTags() != null ? request.excludedTags() : Set.of();
        int desiredMeals = request.mealsCount() > 0 ? request.mealsCount() : 4;

        List<MealOption> allowed = catalog.stream()
                .filter(meal -> Collections.disjoint(meal.tags(), excluded))
                .toList();

        List<MealSlot> slots = List.of(MealSlot.BREAKFAST, MealSlot.LUNCH, MealSlot.DINNER, MealSlot.SNACK);
        List<MealOption> selected = new ArrayList<>();

        for (int i = 0; i < desiredMeals; i++) {
            MealSlot slot = slots.get(i % slots.size());
            List<MealOption> slotCandidates = allowed.stream()
                    .filter(m -> m.slot() == slot)
                    .toList();
            List<MealOption> pool = slotCandidates.isEmpty() ? allowed : slotCandidates;
            if (!pool.isEmpty()) {
                selected.add(pool.get(i % pool.size()));
            }
        }

        int actualCalories = selected.stream().mapToInt(MealOption::calories).sum();
        int actualProtein = selected.stream().mapToInt(MealOption::proteinGrams).sum();
        int actualFat = selected.stream().mapToInt(MealOption::fatGrams).sum();
        int actualCarbs = selected.stream().mapToInt(MealOption::carbsGrams).sum();

        return new GeneratedMenuResponse(
                request.targetCalories(),
                actualCalories,
                actualProtein,
                actualFat,
                actualCarbs,
                excluded,
                selected
        );
    }
}