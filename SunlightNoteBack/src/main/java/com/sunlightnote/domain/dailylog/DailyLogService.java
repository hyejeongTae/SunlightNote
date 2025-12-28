package com.sunlightnote.domain.dailylog;

import java.time.LocalDate;
import java.util.List;

public interface DailyLogService {

	// 날짜 기준 일지 조회
	DailyLogResponseDto getDailyLog(Long userId, LocalDate date);

	// 생성
	DailyLogResponseDto createDailyLog(Long userId, DailyLogRequestDto request);

	// 수정
	DailyLogResponseDto updateDailyLog(Long userId, Long dailyLogId, DailyLogRequestDto request);

	// 삭제
	void deleteDailyLog(Long userId, Long dailyLogId);

	// WeeklySummary/MonthlySummary용 날짜 범위 조회
	List<DailyLogResponseDto> getDailyLogsByDateRange(Long userId, LocalDate startDate, LocalDate endDate);

	// 분석되지 않은 일지 7개 조회 (WeeklySummary용)
	List<DailyLogResponseDto> getUnanalyzedDailyLogs(Long userId);

	// 일지들의 분석 상태를 true로 변경
	void markDailyLogsAsTrue(List<Long> dailyLogIds);

}
