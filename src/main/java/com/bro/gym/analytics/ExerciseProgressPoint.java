package com.bro.gym.analytics;

import java.time.LocalDate;

public record ExerciseProgressPoint(
        LocalDate date,
        double maxWeightKg,
        int repsAtMaxWeight,
        double bestEstimated1Rm,
        double totalTonnageKg,
        int setsCount
) {
}