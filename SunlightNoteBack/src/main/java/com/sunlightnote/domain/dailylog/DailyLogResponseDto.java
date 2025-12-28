package com.sunlightnote.domain.dailylog;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.sunlightnote.domain.dailymeal.meal.DailyMealDto;

public class DailyLogResponseDto {
	private Long id;
	private Long userId;
	private LocalDate date;
	private String emotion;
	private int sleepMinutes;
	private int waterIntakeCup;
	private int totalWalkMinutes;
	private String comment;
	private String commentShort;
	private String dailySummary;
	private Boolean dailyAnalysis;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;

	// 날씨 정보
	private String weatherMain;
	private String weatherIcon;
	private Double weatherTemp;

	// 첫 알 부화 여부
	private boolean isHatched = false;

	// 식사 목록
	private List<DailyMealDto> meals;

	public DailyLogResponseDto() {
	}

	public DailyLogResponseDto(Long id, Long userId, LocalDate date, String emotion, int sleepMinutes,
			int waterIntakeCup, int totalWalkMinutes, String comment, String commentShort,
			String dailySummary, Boolean dailyAnalysis, LocalDateTime createdAt, LocalDateTime updatedAt) {
		this.id = id;
		this.userId = userId;
		this.date = date;
		this.emotion = emotion;
		this.sleepMinutes = sleepMinutes;
		this.waterIntakeCup = waterIntakeCup;
		this.totalWalkMinutes = totalWalkMinutes;
		this.comment = comment;
		this.commentShort = commentShort;
		this.dailySummary = dailySummary;
		this.dailyAnalysis = dailyAnalysis;
		this.createdAt = createdAt;
		this.updatedAt = updatedAt;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public LocalDate getDate() {
		return date;
	}

	public void setDate(LocalDate date) {
		this.date = date;
	}

	public String getEmotion() {
		return emotion;
	}

	public void setEmotion(String emotion) {
		this.emotion = emotion;
	}

	public int getSleepMinutes() {
		return sleepMinutes;
	}

	public void setSleepMinutes(int sleepMinutes) {
		this.sleepMinutes = sleepMinutes;
	}

	public int getWaterIntakeCup() {
		return waterIntakeCup;
	}

	public void setWaterIntakeCup(int waterIntakeCup) {
		this.waterIntakeCup = waterIntakeCup;
	}

	public int getTotalWalkMinutes() {
		return totalWalkMinutes;
	}

	public void setTotalWalkMinutes(int totalWalkMinutes) {
		this.totalWalkMinutes = totalWalkMinutes;
	}

	public String getComment() {
		return comment;
	}

	public void setComment(String comment) {
		this.comment = comment;
	}

	public String getCommentShort() {
		return commentShort;
	}

	public void setCommentShort(String commentShort) {
		this.commentShort = commentShort;
	}

	public Boolean getDailyAnalysis() {
		return dailyAnalysis;
	}

	public void setDailyAnalysis(Boolean dailyAnalysis) {
		this.dailyAnalysis = dailyAnalysis;
	}

	public String getDailySummary() {
		return dailySummary;
	}

	public void setDailySummary(String dailySummary) {
		this.dailySummary = dailySummary;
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

	public String getWeatherMain() {
		return weatherMain;
	}

	public void setWeatherMain(String weatherMain) {
		this.weatherMain = weatherMain;
	}

	public String getWeatherIcon() {
		return weatherIcon;
	}

	public void setWeatherIcon(String weatherIcon) {
		this.weatherIcon = weatherIcon;
	}

	public Double getWeatherTemp() {
		return weatherTemp;
	}

	public void setWeatherTemp(Double weatherTemp) {
		this.weatherTemp = weatherTemp;
	}

	public boolean getIsHatched() {
		return isHatched;
	}

	public void setIsHatched(boolean isHatched) {
		this.isHatched = isHatched;
	}

	public List<DailyMealDto> getMeals() {
		return meals;
	}

	public void setMeals(List<DailyMealDto> meals) {
		this.meals = meals;
	}

	public static DailyLogResponseDto fromModel(DailyLogModel model) {
		if (model == null) {
			return null;
		}

		DailyLogResponseDto dto = new DailyLogResponseDto(
				model.getId(),
				model.getUserId(),
				model.getDate(),
				model.getEmotion(),
				model.getSleepMinutes(),
				model.getWaterIntakeCup(),
				model.getTotalWalkMinutes(),
				model.getComment(),
				model.getCommentShort(),
				model.getDailySummary(),
				model.getDailyAnalysis(),
				model.getCreatedAt(),
				model.getUpdatedAt());

		dto.setWeatherMain(model.getWeatherMain());
		dto.setWeatherIcon(model.getWeatherIcon());
		dto.setWeatherTemp(model.getWeatherTemp());

		return dto;
	}
}
