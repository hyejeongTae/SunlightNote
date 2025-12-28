package com.sunlightnote.domain.dailylog;

import java.time.LocalDate;

public class DailyLogRequestDto {

	private LocalDate date;
	private String emotion;
	private Integer sleepMinutes;
	private Integer waterIntakeCup;
	private Integer totalWalkMinutes;
	private String comment;
	private String commentShort;

	private Double lat;
	private Double lon;

	public DailyLogRequestDto() {
	}

	public DailyLogRequestDto(LocalDate date, String emotion, Integer sleepMinutes, Integer waterIntakeCup,
			Integer totalWalkMinutes, String comment, String commentShort) {
		super();
		this.date = date;
		this.emotion = emotion;
		this.sleepMinutes = sleepMinutes;
		this.waterIntakeCup = waterIntakeCup;
		this.totalWalkMinutes = totalWalkMinutes;
		this.comment = comment;
		this.commentShort = commentShort;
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

	public Integer getSleepMinutes() {
		return sleepMinutes;
	}

	public void setSleepMinutes(Integer sleepMinutes) {
		this.sleepMinutes = sleepMinutes;
	}

	public Integer getWaterIntakeCup() {
		return waterIntakeCup;
	}

	public void setWaterIntakeCup(Integer waterIntakeCup) {
		this.waterIntakeCup = waterIntakeCup;
	}

	public Integer getTotalWalkMinutes() {
		return totalWalkMinutes;
	}

	public void setTotalWalkMinutes(Integer totalWalkMinutes) {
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

	public Double getLat() {
		return lat;
	}

	public void setLat(Double lat) {
		this.lat = lat;
	}

	public Double getLon() {
		return lon;
	}

	public void setLon(Double lon) {
		this.lon = lon;
	}

}