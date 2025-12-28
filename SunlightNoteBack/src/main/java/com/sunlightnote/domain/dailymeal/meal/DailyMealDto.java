package com.sunlightnote.domain.dailymeal.meal;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.sunlightnote.domain.dailymeal.food.DailyMealFoodDto;

/**
 * DailyMeal DTO (식사 + 음식 목록 포함)
 */
public class DailyMealDto {

    private Long id;
    private Long dailyLogId;
    private LocalDate date;
    private String mealType;
    private String imagePath; // 서버 내부 파일 접근용
    private String imageUrl; // 프론트 화면 표시용
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // 음식 목록
    private List<DailyMealFoodDto> foods;

    public DailyMealDto() {
    }

    public DailyMealDto(Long id, Long dailyLogId, LocalDate date, String mealType,
            String imagePath, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.dailyLogId = dailyLogId;
        this.date = date;
        this.mealType = mealType;
        this.imagePath = imagePath;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;

        // imageUrl 생성
        if (imagePath != null && !imagePath.isEmpty()) {
            String filename = imagePath.substring(imagePath.lastIndexOf("/") + 1);
            this.imageUrl = "/uploads/dailymeal/" + filename;
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
        // imagePath 변경 시 imageUrl도 업데이트
        if (imagePath != null && !imagePath.isEmpty()) {
            String filename = imagePath.substring(imagePath.lastIndexOf("/") + 1);
            this.imageUrl = "/uploads/dailymeal/" + filename;
        }
    }

    public String getImageUrl() {
        return imageUrl;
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

    public List<DailyMealFoodDto> getFoods() {
        return foods;
    }

    public void setFoods(List<DailyMealFoodDto> foods) {
        this.foods = foods;
    }

    /**
     * Model을 Dto로 변환
     */
    public static DailyMealDto fromModel(DailyMealModel model) {
        if (model == null) {
            return null;
        }
        return new DailyMealDto(
                model.getId(),
                model.getDailyLogId(),
                model.getDate(),
                model.getMealType(),
                model.getImagePath(),
                model.getCreatedAt(),
                model.getUpdatedAt());
    }
}
