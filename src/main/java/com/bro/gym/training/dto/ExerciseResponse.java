package com.bro.gym.training.dto;

import com.bro.gym.training.Equipment;
import com.bro.gym.training.Exercise;
import com.bro.gym.training.MetricType;
import com.bro.gym.training.MuscleGroup;

public record ExerciseResponse(
        Long id,
        String name,
        MuscleGroup primaryMuscle,
        MuscleGroup secondaryMuscle,
        String movementPattern,
        Equipment equipment,
        MetricType metricType,
        boolean compound,
        boolean active
) {
    public static ExerciseResponse fromEntity(Exercise exercise) {
        if (exercise == null) {
            return null;
        }
        return new ExerciseResponse(
                exercise.getId(),
                exercise.getName(),
                exercise.getPrimaryMuscle(),
                exercise.getSecondaryMuscle(),
                exercise.getMovementPattern(),
                exercise.getEquipment(),
                exercise.getMetricType(),
                exercise.isCompound(),
                exercise.isActive()
        );
    }
}