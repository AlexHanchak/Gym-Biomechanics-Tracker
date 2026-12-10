package com.bro.gym.nutrition;

public record GoalCalculationRequest(
        double weightKg,
        double heightCm,
        int age,
        BiologicalSex sex,
        ActivityLevel activityLevel,
        GoalType goalType
) {
}