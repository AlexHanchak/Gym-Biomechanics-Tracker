package com.bro.gym.training.dto;

import com.bro.gym.training.SetEntry;

public record SetEntryResponse(
        Long id,
        ExerciseResponse exercise,
        int setNumber,
        double weightKg,
        int reps,
        Double rir,
        double tonnage
) {
    public static SetEntryResponse fromEntity(SetEntry entry) {
        return new SetEntryResponse(
                entry.getId(),
                ExerciseResponse.fromEntity(entry.getExercise()),
                entry.getSetNumber(),
                entry.getWeightKg(),
                entry.getReps(),
                entry.getRir(),
                entry.tonnage()
        );
    }
}