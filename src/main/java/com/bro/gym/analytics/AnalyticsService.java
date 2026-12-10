package com.bro.gym.analytics;

import com.bro.gym.training.WorkoutSession;
import com.bro.gym.training.WorkoutService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final WorkoutService workoutService;

    @Transactional(readOnly = true)
    public AnalyticsSummaryResponse getSummary(Long userId, LocalDate from, LocalDate to) {
        LocalDate effectiveTo = to != null ? to : LocalDate.now();
        LocalDate effectiveFrom = from != null ? from : effectiveTo.minusDays(30);

        List<WorkoutSession> sessions = workoutService.listUserSessions(userId, effectiveFrom, effectiveTo);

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
}