package com.bro.gym.training;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface WorkoutSessionRepository extends JpaRepository<WorkoutSession, Long> {

    List<WorkoutSession> findAllByUser_IdOrderBySessionDateDescIdDesc(Long userId);

    List<WorkoutSession> findAllByUser_IdAndSessionDateBetweenOrderBySessionDateDescIdDesc(
            Long userId,
            LocalDate start,
            LocalDate end
    );

    List<WorkoutSession> findAllBySessionDateBetweenOrderBySessionDateDesc(
            LocalDate start,
            LocalDate end
    );
}