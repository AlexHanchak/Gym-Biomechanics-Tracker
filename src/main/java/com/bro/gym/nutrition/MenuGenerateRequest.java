package com.bro.gym.nutrition;

import java.util.Set;

public record MenuGenerateRequest(
        int targetCalories,
        int targetProteinGrams,
        Set<DietaryTag> excludedTags,
        int mealsCount
) {
}