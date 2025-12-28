package com.sunlightnote.domain.weeklysummary;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class WeeklySummaryScoreModel {
    Long id;
    Long userId;
    int year;
    int month;
    int week;
    int sleepScore;
    int waterScore;
    int walkScore;
    int mealScore;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}
