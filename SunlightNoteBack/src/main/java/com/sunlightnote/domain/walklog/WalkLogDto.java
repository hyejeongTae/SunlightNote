package com.sunlightnote.domain.walklog;

import java.time.LocalDateTime;

public class WalkLogDto {
	private Long id;
	private Long dailyLogId;
	private Long userId;
	private LocalDateTime startTime;
	private LocalDateTime endTime;

	public WalkLogDto() {
	}

	public WalkLogDto(Long id, Long dailyLogId, Long userId, LocalDateTime startTime, LocalDateTime endTime) {
		this.id = id;
		this.dailyLogId = dailyLogId;
		this.userId = userId;
		this.startTime = startTime;
		this.endTime = endTime;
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

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public LocalDateTime getStartTime() {
		return startTime;
	}

	public void setStartTime(LocalDateTime startTime) {
		this.startTime = startTime;
	}

	public LocalDateTime getEndTime() {
		return endTime;
	}

	public void setEndTime(LocalDateTime endTime) {
		this.endTime = endTime;
	}

	// WalkLogModel -> WalkLogDto 변환 메소드
	public static WalkLogDto fromModel(WalkLogModel model) {
		if (model == null) {
			return null;
		}
		return new WalkLogDto(
				model.getId(),
				model.getDailyLogId(),
				model.getUserId(),
				model.getStartTime(),
				model.getEndTime());
	}

}
