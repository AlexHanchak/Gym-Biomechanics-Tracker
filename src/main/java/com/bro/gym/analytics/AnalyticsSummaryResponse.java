package com.bro.gym.analytics;

import java.time.LocalDate;

public record AnalyticsSummaryResponse(
        Long userId,
        LocalDate from,
        LocalDate to,
        int workoutSessionsCount,
        int totalSetsCount,
        double totalTonnageKg,
        LocalDate lastSessionDate,
        String statusNote
) {
}