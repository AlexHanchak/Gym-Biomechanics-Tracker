package com.bro.gym.training;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Entity
@Table(name = "exercises")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Exercise {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MuscleGroup primaryMuscle;

    @Enumerated(EnumType.STRING)
    private MuscleGroup secondaryMuscle;

    private String movementPattern;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(nullable = false)
    private Equipment equipment = Equipment.BARBELL;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(nullable = false)
    private MetricType metricType = MetricType.WEIGHT_REPS;

    @Builder.Default
    @Column(nullable = false)
    private boolean compound = false;

    @Builder.Default
    @Column(nullable = false)
    private boolean active = true;
}