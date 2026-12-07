package com.bro.gym.nutrition;

import java.time.LocalDate;
import java.util.List;

public record MealPlanResponse(
        Long id,
        Long userId,
        LocalDate planDate,
        int targetKcal,
        int actualKcal,
        double proteinGrams,
        double fatGrams,
        double carbsGrams,
        MealPlanStatus status,
        List<Item> items
) {
    public record Item(
            Long id,
            Long foodItemId,
            String foodName,
            String category,
            String mealSlot,
            double grams
    ) {
    }

    public static MealPlanResponse from(MealPlan plan) {
        List<Item> mappedItems = plan.getItems().stream()
                .map(item -> new Item(
                        item.getId(),
                        item.getFoodItem().getId(),
                        item.getFoodItem().getName(),
                        item.getFoodItem().getCategory(),
                        item.getMealSlot(),
                        item.getGrams()
                ))
                .toList();

        double protein = 0.0;
        double fat = 0.0;
        double carbs = 0.0;

        for (MealPlanItem item : plan.getItems()) {
            FoodItem food = item.getFoodItem();
            double factor = item.getGrams() / 100.0;
            protein += food.getProteinPer100g() * factor;
            fat += food.getFatPer100g() * factor;
            carbs += food.getCarbsPer100g() * factor;
        }

        Long userId = plan.getUser() != null ? plan.getUser().getId() : null;

        return new MealPlanResponse(
                plan.getId(),
                userId,
                plan.getPlanDate(),
                plan.getTargetKcal(),
                plan.getActualKcal(),
                round1(protein),
                round1(fat),
                round1(carbs),
                plan.getStatus(),
                mappedItems
        );
    }

    private static double round1(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}