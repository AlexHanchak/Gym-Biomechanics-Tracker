package com.bro.gym.training.dto;

import java.time.LocalDate;

public record CreateSessionRequest(
        Long userId,
        LocalDate sessionDate,
        String notes
) {
}