package com.bro.gym.biomechanics;

import com.bro.gym.training.SetEntry;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

interface SetEntryLookupRepository extends JpaRepository<SetEntry, Long> {
}

interface MovementMetricRepository extends JpaRepository<MovementMetric, Long> {
    List<MovementMetric> findBySetEntryIdOrderByRecordedAtAsc(Long setEntryId);
}

@Service
@RequiredArgsConstructor
public class BiomechanicsService {

    private final MovementMetricRepository movementMetricRepository;
    private final SetEntryLookupRepository setEntryLookupRepository;

    public record MetricRequest(
            @PositiveOrZero Double minAngleDeg,
            @PositiveOrZero Double peakAngleDeg,
            @Positive Double eccentricSec,
            @Positive Double concentricSec,
            @DecimalMin("0.0") @DecimalMax("1.0") Double stabilityScore,
            String notes
    ) {
    }

    public record MetricResponse(
            Long id,
            Long setEntryId,
            Double minAngleDeg,
            Double peakAngleDeg,
            Double romDeg,
            Double eccentricSec,
            Double concentricSec,
            Double stabilityScore,
            String notes,
            Instant recordedAt
    ) {
        public static MetricResponse from(MovementMetric m) {
            Double rom = (m.getMinAngleDeg() != null && m.getPeakAngleDeg() != null)
                    ? Math.abs(m.getPeakAngleDeg() - m.getMinAngleDeg())
                    : null;
            return new MetricResponse(
                    m.getId(),
                    m.getSetEntry().getId(),
                    m.getMinAngleDeg(),
                    m.getPeakAngleDeg(),
                    rom,
                    m.getEccentricSec(),
                    m.getConcentricSec(),
                    m.getStabilityScore(),
                    m.getNotes(),
                    m.getRecordedAt()
            );
        }
    }

    @Transactional
    public MetricResponse recordMetric(Long setEntryId, MetricRequest req) {
        SetEntry setEntry = setEntryLookupRepository.findById(setEntryId)
                .orElseThrow(() -> new IllegalArgumentException("SetEntry not found: " + setEntryId));

        MovementMetric metric = MovementMetric.builder()
                .setEntry(setEntry)
                .minAngleDeg(req.minAngleDeg())
                .peakAngleDeg(req.peakAngleDeg())
                .eccentricSec(req.eccentricSec())
                .concentricSec(req.concentricSec())
                .stabilityScore(req.stabilityScore())
                .notes(req.notes())
                .build();

        return MetricResponse.from(movementMetricRepository.save(metric));
    }

    @Transactional(readOnly = true)
    public List<MetricResponse> getMetricsForSet(Long setEntryId) {
        return movementMetricRepository.findBySetEntryIdOrderByRecordedAtAsc(setEntryId).stream()
                .map(MetricResponse::from)
                .toList();
    }
}