package com.sunlightnote.domain.dailymeal.food;

import java.time.LocalDateTime;

import com.sunlightnote.domain.meal.MealDto;

public class DailyMealFoodDto {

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

    public DailyMealFoodDto() {
    }

    public DailyMealFoodDto(Long id, Long dailyMealId, Long mealId, String customMeal,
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

    /**
     * Model을 Dto로 변환
     */
    public static DailyMealFoodDto fromModel(DailyMealFoodModel model) {
        if (model == null) {
            return null;
        }
        DailyMealFoodDto dto = new DailyMealFoodDto(
                model.getId(),
                model.getDailyMealId(),
                model.getMealId(),
                model.getCustomMeal(),
                model.getCarbs(),
                model.getPro(),
                model.getFat(),
                model.getCreatedAt(),
                model.getUpdatedAt());
        dto.setMeal(model.getMeal());
        return dto;
    }
}
