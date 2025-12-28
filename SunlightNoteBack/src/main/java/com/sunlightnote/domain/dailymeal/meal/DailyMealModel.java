package com.sunlightnote.domain.dailymeal.meal;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class DailyMealModel {

    private Long id;
    private Long dailyLogId;
    private LocalDate date;
    private String mealType; // "BREAKFAST", "LUNCH", "DINNER", "SNACK"
    private String imagePath;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public DailyMealModel() {
    }

    public DailyMealModel(Long id, Long dailyLogId, LocalDate date, String mealType,
            String imagePath, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.dailyLogId = dailyLogId;
        this.date = date;
        this.mealType = mealType;
        this.imagePath = imagePath;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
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
}
