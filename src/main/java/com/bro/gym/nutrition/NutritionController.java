package com.bro.gym.nutrition;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/nutrition")
@RequiredArgsConstructor
public class NutritionController {

    private final FoodItemRepository foodItemRepository;
    private final MealPlanService mealPlanService;
    private final NutritionPlannerService nutritionPlannerService;

    @PostMapping("/foods")
    @ResponseStatus(HttpStatus.CREATED)
    public FoodItem createFood(@RequestBody FoodItem foodItem) {
        return foodItemRepository.save(foodItem);
    }

    @GetMapping("/foods")
    public List<FoodItem> listFoods() {
        return foodItemRepository.findAll();
    }

    @PostMapping("/target")
    public NutritionTargetResponse calculateTarget(@RequestBody GoalCalculationRequest request) {
        return nutritionPlannerService.calculateTarget(request);
    }

    @PostMapping("/menu/generate")
    public GeneratedMenuResponse generateMenu(@RequestBody MenuGenerateRequest request) {
        return nutritionPlannerService.generateMenu(request);
    }

    @PostMapping("/plans/draft")
    @ResponseStatus(HttpStatus.CREATED)
    public MealPlanResponse generateDraft(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Integer targetKcal,
            @RequestParam(required = false) Double targetProtein,
            @RequestParam(required = false) Set<DietaryTag> excludedTags
    ) {
        return mealPlanService.generateDraftPlan(userId, targetKcal, targetProtein, excludedTags);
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