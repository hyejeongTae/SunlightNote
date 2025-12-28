package com.sunlightnote.domain.weeklysummary;

import java.util.List;
import java.util.Map;

public interface WeeklySummaryService {

    // 데일리 요약 코멘트 조회
    public Map<Integer, String> getDailyShort(Long userId, int year, int month, int day);

    // 주간 분석 데이터 조회
    public List<Map<Integer, Integer>> getWeeklyAnalysis(Long userId, int year, int month, int day);
}
