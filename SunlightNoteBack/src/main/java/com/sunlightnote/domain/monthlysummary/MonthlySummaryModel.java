package com.sunlightnote.domain.monthlysummary;

import lombok.Getter;
import lombok.Setter;
import java.util.Map;

@Getter
@Setter
public class MonthlySummaryModel {
    Long id;
    Long userId;
    int year;
    int month;
    String emotionMap;
    String monthlyComment;
    String createdAt;
    String updatedAt;
}
