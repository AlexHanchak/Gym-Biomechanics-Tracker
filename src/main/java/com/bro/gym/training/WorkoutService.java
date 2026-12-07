package com.bro.gym.training;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WorkoutService {

    private final ExerciseRepository exerciseRepository;
    private final WorkoutSessionRepository sessionRepository;

    public Exercise createExercise(Exercise exercise) {
        return exerciseRepository.save(exercise);
    }

    public List<Exercise> listExercises() {
        return exerciseRepository.findAll();
    }

    @Transactional
    public WorkoutSession createSession(LocalDate date, String notes) {
        WorkoutSession session = WorkoutSession.builder()
                .sessionDate(date != null ? date : LocalDate.now())
                .notes(notes)
                .build();
        return sessionRepository.save(session);
    }

    @Transactional
    public WorkoutSession addSet(Long sessionId, Long exerciseId, int setNumber, double weightKg, int reps, Double rir) {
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
        return sessionRepository.save(session);
    }

    public double calculateSessionTonnage(Long sessionId) {
        WorkoutSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("WorkoutSession not found: " + sessionId));
        return session.getSets().stream()
                .mapToDouble(SetEntry::tonnage)
                .sum();
    }
}