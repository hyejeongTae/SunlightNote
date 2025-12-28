package com.sunlightnote.domain.monthlysummary;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Map;

@Getter
@Setter
public class MonthlySummaryDto {
    Long id;
    Long userId;
    int year;
    int month;
    String emotionMap;
    String monthlyComment;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}
