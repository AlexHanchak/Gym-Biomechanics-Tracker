package com.bro.gym.nutrition;

import java.util.Set;

public record MealOption(
        String id,
        String name,
        MealSlot slot,
        int calories,
        int proteinGrams,
        int fatGrams,
        int carbsGrams,
        Set<DietaryTag> tags
) {
}