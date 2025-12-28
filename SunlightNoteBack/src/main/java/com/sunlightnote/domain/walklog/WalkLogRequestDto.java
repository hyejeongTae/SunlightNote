package com.sunlightnote.domain.walklog;

import java.time.LocalDate;

public class WalkLogRequestDto {

    private Long userId;
    private LocalDate date;

    public WalkLogRequestDto() {
    }

    public WalkLogRequestDto(Long userId, LocalDate date) {
        this.userId = userId;
        this.date = date;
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
}
