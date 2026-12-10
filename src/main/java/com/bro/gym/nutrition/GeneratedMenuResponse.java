package com.bro.gym.nutrition;

import java.util.List;
import java.util.Set;

public record GeneratedMenuResponse(
        int targetCalories,
        int actualCalories,
        int actualProteinGrams,
        int actualFatGrams,
        int actualCarbsGrams,
        Set<DietaryTag> excludedTags,
        List<MealOption> meals
) {
}