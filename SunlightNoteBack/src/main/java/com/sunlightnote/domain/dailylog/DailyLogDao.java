package com.sunlightnote.domain.dailylog;

import java.time.LocalDate;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface DailyLogDao {

	DailyLogModel findById(@Param("id") Long id);

	DailyLogModel findByUserIdAndDate(@Param("userId") Long userId, @Param("date") LocalDate date);

	int insert(DailyLogModel dailyLog);

	int update(DailyLogModel dailyLog);

	int delete(@Param("id") Long id);

	// WeeklySummary/MonthlySummary용 날짜 범위 조회
	List<DailyLogModel> findByUserIdAndDateRange(
			@Param("userId") Long userId,
			@Param("startDate") LocalDate startDate,
			@Param("endDate") LocalDate endDate);

	// 분석되지 않은 일지 7개 조회 (WeeklySummary용)
	List<DailyLogModel> findTop7ByUserIdAndDailyAnalysisFalse(@Param("userId") Long userId);

	// 일지들의 분석 상태 일괄 업데이트
	int updateDailyAnalysisStatus(@Param("ids") List<Long> ids, @Param("status") boolean status);

    //dailylog 작성된 개수 조회
    int countByUserId(@Param("userId") Long userId);

    //userid 일치 log 최근 1개만 조회
    DailyLogModel findByUserId(@Param("userId") Long userId);
}
