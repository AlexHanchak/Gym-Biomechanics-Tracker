package com.bro.gym.training;

import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/workouts")
@RequiredArgsConstructor
public class WorkoutController {

    private final WorkoutService workoutService;

    public record CreateSessionRequest(
            Long userId,
            LocalDate sessionDate,
            String notes
    ) {
    }

    public record AddSetRequest(
            Long exerciseId,
            int setNumber,
            double weightKg,
            int reps,
            Double rir
    ) {
    }

    @PostMapping("/exercises")
    @ResponseStatus(HttpStatus.CREATED)
    public Exercise createExercise(@RequestBody Exercise exercise) {
        return workoutService.createExercise(exercise);
    }

    @GetMapping("/exercises")
    public List<Exercise> listExercises() {
        return workoutService.listExercises();
    }

    @PostMapping("/sessions")
    @ResponseStatus(HttpStatus.CREATED)
    public WorkoutSession createSession(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) String notes,
            @RequestBody(required = false) CreateSessionRequest body
    ) {
        Long resolvedUserId = userId != null ? userId : (body != null ? body.userId() : null);
        LocalDate resolvedDate = date != null ? date : (body != null ? body.sessionDate() : null);
        String resolvedNotes = notes != null ? notes : (body != null ? body.notes() : null);
        return workoutService.createSession(resolvedUserId, resolvedDate, resolvedNotes);
    }

    @GetMapping("/sessions")
    public List<WorkoutSession> listSessions(
            @RequestParam Long userId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return workoutService.listUserSessions(userId, from, to);
    }

    @PostMapping("/sessions/{sessionId}/sets")
    public WorkoutSession addSet(@PathVariable Long sessionId, @RequestBody AddSetRequest request) {
        return workoutService.addSet(
                sessionId,
                request.exerciseId(),
                request.setNumber(),
                request.weightKg(),
                request.reps(),
                request.rir()
        );
    }

    @GetMapping("/sessions/{sessionId}/tonnage")
    public double getSessionTonnage(@PathVariable Long sessionId) {
        return workoutService.calculateSessionTonnage(sessionId);
    }
}