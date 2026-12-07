package com.bro.gym.nutrition;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "food_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FoodItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(nullable = false)
    private String category; // PROTEIN, GRAINS, DAIRY, VEGETABLES, FATS

    // Значения на 100 г продукта
    private double kcalPer100g;
    private double proteinPer100g;
    private double fatPer100g;
    private double carbsPer100g;
}