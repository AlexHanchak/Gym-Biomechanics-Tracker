package com.bro.gym.analytics;

import com.bro.gym.training.SetEntry;
import com.bro.gym.training.WorkoutService;
import com.bro.gym.training.WorkoutSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final WorkoutService workoutService;

    @Transactional(readOnly = true)
    public AnalyticsSummaryResponse getSummary(Long userId, LocalDate from, LocalDate to) {
        LocalDate effectiveTo = to != null ? to : LocalDate.now();
        LocalDate effectiveFrom = from != null ? from : effectiveTo.minusDays(30);

        List<WorkoutSession> sessions = workoutService.findUserSessionEntities(userId, effectiveFrom, effectiveTo);

        int sessionsCount = sessions.size();
        int setsCount = sessions.stream()
                .mapToInt(s -> s.getSets().size())
                .sum();
        double tonnageKg = sessions.stream()
                .flatMap(s -> s.getSets().stream())
                .mapToDouble(set -> set.tonnage())
                .sum();
        LocalDate lastSession = sessions.stream()
                .map(WorkoutSession::getSessionDate)
                .filter(d -> d != null)
                .max(Comparator.naturalOrder())
                .orElse(null);

        return new AnalyticsSummaryResponse(
                userId,
                effectiveFrom,
                effectiveTo,
                sessionsCount,
                setsCount,
                tonnageKg,
                lastSession,
                "Training summary active; nutrition and biomechanics aggregations can be plugged in next"
        );
    }

    @Transactional(readOnly = true)
    public List<ExerciseProgressPoint> getExerciseProgress(
            Long userId,
            Long exerciseId,
            LocalDate from,
            LocalDate to
    ) {
        List<WorkoutSession> sessions = workoutService.findUserSessionEntities(userId, from, to);

        Map<LocalDate, List<SetEntry>> setsByDate = new TreeMap<>();
        for (WorkoutSession session : sessions) {
            if (session.getSessionDate() == null || session.getSets() == null) {
                continue;
            }
            for (SetEntry entry : session.getSets()) {
                if (entry.getExercise() != null && exerciseId.equals(entry.getExercise().getId())) {
                    setsByDate.computeIfAbsent(session.getSessionDate(), k -> new ArrayList<>())
                            .add(entry);
                }
            }
        }

        List<ExerciseProgressPoint> points = new ArrayList<>();
        for (Map.Entry<LocalDate, List<SetEntry>> mapEntry : setsByDate.entrySet()) {
            LocalDate date = mapEntry.getKey();
            List<SetEntry> daySets = mapEntry.getValue();

            SetEntry bestSet = daySets.stream()
                    .max(Comparator.comparingDouble(SetEntry::getWeightKg)
                            .thenComparingInt(SetEntry::getReps))
                    .orElseThrow();

            double bestE1rm = daySets.stream()
                    .mapToDouble(s -> s.getReps() <= 1
                            ? s.getWeightKg()
                            : s.getWeightKg() * (1.0 + s.getReps() / 30.0))
                    .max()
                    .orElse(0.0);

            double tonnage = daySets.stream()
                    .mapToDouble(SetEntry::tonnage)
                    .sum();

            points.add(new ExerciseProgressPoint(
                    date,
                    bestSet.getWeightKg(),
                    bestSet.getReps(),
                    Math.round(bestE1rm * 10.0) / 10.0,
                    tonnage,
                    daySets.size()
            ));
        }
        return points;
    }
}