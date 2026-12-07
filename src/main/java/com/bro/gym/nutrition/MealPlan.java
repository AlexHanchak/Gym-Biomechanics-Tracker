package com.bro.gym.nutrition;

import com.bro.gym.user.GymUser;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "meal_plans")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MealPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private GymUser user;

    private LocalDate planDate;
    private int targetKcal;
    private int actualKcal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private MealPlanStatus status = MealPlanStatus.DRAFT;

    @OneToMany(mappedBy = "mealPlan", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<MealPlanItem> items = new ArrayList<>();

    public void addItem(MealPlanItem item) {
        item.setMealPlan(this);
        this.items.add(item);
    }

    public void recalculateTotals() {
        double sumKcal = 0.0;
        for (MealPlanItem item : items) {
            double factor = item.getGrams() / 100.0;
            sumKcal += item.getFoodItem().getKcalPer100g() * factor;
        }
        this.actualKcal = (int) Math.round(sumKcal);
    }
}