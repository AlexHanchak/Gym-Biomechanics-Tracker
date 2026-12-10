package com.bro.gym.nutrition;

public record NutritionTargetResponse(
        GoalType goalType,
        int bmrKcal,
        int tdeeKcal,
        int targetCalories,
        int proteinGrams,
        int fatGrams,
        int carbsGrams,
        String strategyNote
) {
}