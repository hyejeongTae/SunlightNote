package com.sunlightnote.domain.dailymeal;

import java.time.LocalDate;
import java.util.List;

import com.sunlightnote.domain.dailymeal.food.DailyMealFoodDto;

public class DailyMealRequestDto {

    private Long dailyLogId;
    private LocalDate date;
    private String mealType; // "BREAKFAST", "LUNCH", "DINNER", "SNACK"

    // 음식 목록
    private List<FoodItemDto> foods;

    public DailyMealRequestDto() {
    }

    public Long getDailyLogId() {
        return dailyLogId;
    }

    public void setDailyLogId(Long dailyLogId) {
        this.dailyLogId = dailyLogId;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getMealType() {
        return mealType;
    }

    public void setMealType(String mealType) {
        this.mealType = mealType;
    }

    public List<FoodItemDto> getFoods() {
        return foods;
    }

    public void setFoods(List<FoodItemDto> foods) {
        this.foods = foods;
    }

    /**
     * 음식 항목 DTO (요청용)
     */
    public static class FoodItemDto {
        private Long mealId; // 사전 등록된 음식 ID
        private String mealName; // 사전 등록된 음식 이름 (ID 대신 이름으로 검색 가능)
        private String customMeal; // 커스텀 음식명

        private Integer carbs;
        private Integer pro;
        private Integer fat;

        public FoodItemDto() {
        }

        public Long getMealId() {
            return mealId;
        }

        public void setMealId(Long mealId) {
            this.mealId = mealId;
        }

        public String getMealName() {
            return mealName;
        }

        public void setMealName(String mealName) {
            this.mealName = mealName;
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
    }
}
