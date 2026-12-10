package com.bro.gym.nutrition;

import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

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

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "food_item_dietary_tags", joinColumns = @JoinColumn(name = "food_item_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "tag", nullable = false)
    @Builder.Default
    private Set<DietaryTag> dietaryTags = new HashSet<>();
}