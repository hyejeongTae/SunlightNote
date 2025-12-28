package com.sunlightnote.domain.walklog;

import java.time.LocalDateTime;

public class WalkLogResponseDto {

    private Long id;
    private Long dailyLogId;
    private Long userId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer durationMinutes;

    public WalkLogResponseDto() {
    }

    public WalkLogResponseDto(Long id, Long dailyLogId, Long userId,
            LocalDateTime startTime, LocalDateTime endTime,
            Integer durationMinutes) {
        this.id = id;
        this.dailyLogId = dailyLogId;
        this.userId = userId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.durationMinutes = durationMinutes;
    }

    public Long getId() {
        return id;
    }

    public Long getDailyLogId() {
        return dailyLogId;
    }

    public Long getUserId() {
        return userId;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setDailyLogId(Long dailyLogId) {
        this.dailyLogId = dailyLogId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    // WalkLogModel -> ResponseDto 변환
    public static WalkLogResponseDto fromModel(WalkLogModel model) {
        if (model == null) {
            return null;
        }
        return new WalkLogResponseDto(
                model.getId(),
                model.getDailyLogId(),
                model.getUserId(),
                model.getStartTime(),
                model.getEndTime(),
                model.getDurationMinutes());
    }
}
