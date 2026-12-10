package com.bro.gym.training;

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

    public Exercise createExercise(Exercise exercise) {
        return exerciseRepository.save(exercise);
    }

    public List<Exercise> listExercises() {
        return exerciseRepository.findAll();
    }

    @Transactional
    public WorkoutSession createSession(Long userId, LocalDate date, String notes) {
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
        return sessionRepository.save(session);
    }

    @Transactional(readOnly = true)
    public List<WorkoutSession> listUserSessions(Long userId, LocalDate from, LocalDate to) {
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

    @Transactional
    public WorkoutSession addSet(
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
        sessionRepository.save(session);
        Hibernate.initialize(session.getSets());
        session.getSets().forEach(set -> Hibernate.initialize(set.getExercise()));
        return session;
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
        return listUserSessions(userId, from, to).stream()
                .flatMap(session -> session.getSets().stream())
                .mapToDouble(SetEntry::tonnage)
                .sum();
    }
}