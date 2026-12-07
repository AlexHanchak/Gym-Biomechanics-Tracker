package com.bro.gym.nutrition;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "nutrition_goals")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NutritionGoal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String profileName;

    @Enumerated(EnumType.STRING)
    private GoalType goalType;

    private int targetKcal;
    private int targetProteinGrams;
    private int targetFatGrams;
    private int targetCarbsGrams;
}