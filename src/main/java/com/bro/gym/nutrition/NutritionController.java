package com.bro.gym.nutrition;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/nutrition")
@RequiredArgsConstructor
public class NutritionController {

    private final FoodItemRepository foodItemRepository;
    private final MealPlanService mealPlanService;

    @PostMapping("/foods")
    @ResponseStatus(HttpStatus.CREATED)
    public FoodItem createFood(@RequestBody FoodItem foodItem) {
        return foodItemRepository.save(foodItem);
    }

    @GetMapping("/foods")
    public List<FoodItem> listFoods() {
        return foodItemRepository.findAll();
    }

    @PostMapping("/plans/draft")
    @ResponseStatus(HttpStatus.CREATED)
    public MealPlanResponse generateDraft(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Integer targetKcal,
            @RequestParam(required = false) Double targetProtein
    ) {
        return mealPlanService.generateDraftPlan(userId, targetKcal, targetProtein);
    }

    @PostMapping("/plans/{planId}/confirm")
    public MealPlanResponse confirmPlan(@PathVariable Long planId) {
        return mealPlanService.confirmPlan(planId);
    }

    @GetMapping("/plans/{planId}/shopping-list")
    public List<MealPlanService.ShoppingEntry> getShoppingList(
            @PathVariable Long planId,
            @RequestParam(defaultValue = "WEEK") ShoppingPeriod period
    ) {
        return mealPlanService.buildShoppingList(planId, period);
    }
}