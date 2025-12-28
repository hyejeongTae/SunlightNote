package com.sunlightnote.domain.dailymeal.food;

import java.time.LocalDateTime;

import com.sunlightnote.domain.meal.MealDto;

/**
 * DailyMealFood 모델 (개별 음식)
 */
public class DailyMealFoodModel {

    private Long id;
    private Long dailyMealId;
    private Long mealId;
    private String customMeal;

    private Integer carbs;
    private Integer pro;
    private Integer fat;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private MealDto meal;

    public DailyMealFoodModel() {
    }

    public DailyMealFoodModel(Long id, Long dailyMealId, Long mealId, String customMeal,
            Integer carbs, Integer pro, Integer fat,
            LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.dailyMealId = dailyMealId;
        this.mealId = mealId;
        this.customMeal = customMeal;
        this.carbs = carbs;
        this.pro = pro;
        this.fat = fat;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getDailyMealId() {
        return dailyMealId;
    }

    public void setDailyMealId(Long dailyMealId) {
        this.dailyMealId = dailyMealId;
    }

    public Long getMealId() {
        return mealId;
    }

    public void setMealId(Long mealId) {
        this.mealId = mealId;
    }

    public String getCustomMeal() {
        return customMeal;
    }

    public void setCustomMeal(String customMeal) {
        this.customMeal = customMeal;
    }

    public Integer getCarbs() {
        return carbs;
    }

    public void setCarbs(Integer carbs) {
        this.carbs = carbs;
    }

    public Integer getPro() {
        return pro;
    }

    public void setPro(Integer pro) {
        this.pro = pro;
    }

    public Integer getFat() {
        return fat;
    }

    public void setFat(Integer fat) {
        this.fat = fat;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public MealDto getMeal() {
        return meal;
    }

    public void setMeal(MealDto meal) {
        this.meal = meal;
    }
}
