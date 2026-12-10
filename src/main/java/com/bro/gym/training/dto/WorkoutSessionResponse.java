package com.bro.gym.training.dto;

import com.bro.gym.training.WorkoutSession;

import java.time.LocalDate;
import java.util.List;

public record WorkoutSessionResponse(
        Long id,
        Long userId,
        LocalDate sessionDate,
        String notes,
        List<SetEntryResponse> sets,
        double totalTonnage
) {
    public static WorkoutSessionResponse fromEntity(WorkoutSession session) {
        List<SetEntryResponse> setDtos = session.getSets() == null
                ? List.of()
                : session.getSets().stream()
                .map(SetEntryResponse::fromEntity)
                .toList();

        double sessionTonnage = setDtos.stream()
                .mapToDouble(SetEntryResponse::tonnage)
                .sum();

        Long ownerId = session.getUser() != null ? session.getUser().getId() : null;

        return new WorkoutSessionResponse(
                session.getId(),
                ownerId,
                session.getSessionDate(),
                session.getNotes(),
                setDtos,
                sessionTonnage
        );
    }
}