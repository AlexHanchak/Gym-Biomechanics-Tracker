package com.bro.gym.training.dto;

public record AddSetRequest(
        Long exerciseId,
        int setNumber,
        double weightKg,
        int reps,
        Double rir
) {
}