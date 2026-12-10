package com.bro.gym.training;

import com.bro.gym.training.dto.ExerciseResponse;
import com.bro.gym.training.dto.WorkoutSessionResponse;
import com.bro.gym.user.GymUser;
import com.bro.gym.user.GymUserRepository;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WorkoutService {

    private final ExerciseRepository exerciseRepository;
    private final WorkoutSessionRepository sessionRepository;
    private final GymUserRepository userRepository;

    @Transactional
    public ExerciseResponse createExercise(Exercise exercise) {
        Exercise saved = exerciseRepository.save(exercise);
        return ExerciseResponse.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    public List<ExerciseResponse> listExercises() {
        return exerciseRepository.findAll().stream()
                .map(ExerciseResponse::fromEntity)
                .toList();
    }

    @Transactional
    public WorkoutSessionResponse createSession(Long userId, LocalDate date, String notes) {
        if (userId == null) {
            throw new IllegalArgumentException("userId is required");
        }
        GymUser user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("GymUser not found: " + userId));

        WorkoutSession session = WorkoutSession.builder()
                .user(user)
                .sessionDate(date != null ? date : LocalDate.now())
                .notes(notes)
                .build();
        WorkoutSession saved = sessionRepository.save(session);
        return WorkoutSessionResponse.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    public List<WorkoutSession> findUserSessionEntities(Long userId, LocalDate from, LocalDate to) {
        if (userId == null) {
            throw new IllegalArgumentException("userId is required");
        }
        if (!userRepository.existsById(userId)) {
            throw new IllegalArgumentException("GymUser not found: " + userId);
        }

        List<WorkoutSession> sessions = (from != null && to != null)
                ? sessionRepository.findAllByUser_IdAndSessionDateBetweenOrderBySessionDateDescIdDesc(
                userId, from, to
        )
                : sessionRepository.findAllByUser_IdOrderBySessionDateDescIdDesc(userId);

        sessions.forEach(session -> {
            Hibernate.initialize(session.getSets());
            session.getSets().forEach(entry -> Hibernate.initialize(entry.getExercise()));
        });
        return sessions;
    }

    @Transactional(readOnly = true)
    public List<WorkoutSessionResponse> listUserSessions(Long userId, LocalDate from, LocalDate to) {
        return findUserSessionEntities(userId, from, to).stream()
                .map(WorkoutSessionResponse::fromEntity)
                .toList();
    }

    @Transactional
    public WorkoutSessionResponse addSet(
            Long sessionId,
            Long exerciseId,
            int setNumber,
            double weightKg,
            int reps,
            Double rir
    ) {
        WorkoutSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("WorkoutSession not found: " + sessionId));
        Exercise exercise = exerciseRepository.findById(exerciseId)
                .orElseThrow(() -> new IllegalArgumentException("Exercise not found: " + exerciseId));

        SetEntry entry = SetEntry.builder()
                .exercise(exercise)
                .setNumber(setNumber)
                .weightKg(weightKg)
                .reps(reps)
                .rir(rir)
                .build();
        session.addSet(entry);
        WorkoutSession saved = sessionRepository.save(session);
        return WorkoutSessionResponse.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    public double calculateSessionTonnage(Long sessionId) {
        WorkoutSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("WorkoutSession not found: " + sessionId));
        return session.getSets().stream()
                .mapToDouble(SetEntry::tonnage)
                .sum();
    }

    @Transactional(readOnly = true)
    public double calculateUserTotalTonnage(Long userId, LocalDate from, LocalDate to) {
        return findUserSessionEntities(userId, from, to).stream()
                .flatMap(session -> session.getSets().stream())
                .mapToDouble(SetEntry::tonnage)
                .sum();
    }
}