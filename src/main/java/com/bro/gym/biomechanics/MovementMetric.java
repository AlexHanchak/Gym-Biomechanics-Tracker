package com.bro.gym.biomechanics;

import com.bro.gym.training.SetEntry;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "movement_metrics")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MovementMetric {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "set_entry_id", nullable = false)
    private SetEntry setEntry;

    private Double minAngleDeg;

    private Double peakAngleDeg;

    private Double eccentricSec;

    private Double concentricSec;

    private Double stabilityScore;

    private String notes;

    @Builder.Default
    @Column(nullable = false, updatable = false)
    private Instant recordedAt = Instant.now();
}