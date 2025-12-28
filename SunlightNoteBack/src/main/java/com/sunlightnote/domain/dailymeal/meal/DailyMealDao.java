package com.sunlightnote.domain.dailymeal.meal;

import java.time.LocalDate;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface DailyMealDao {

        // 조회
        DailyMealModel selectById(@Param("id") Long id);

        List<DailyMealModel> selectAll();

        List<DailyMealModel> selectByDailyLogId(@Param("dailyLogId") Long dailyLogId);

        // 특정 식사 조회 (daily_log_id + meal_type)
        DailyMealModel selectByDailyLogIdAndMealType(
                        @Param("dailyLogId") Long dailyLogId,
                        @Param("mealType") String mealType);

        // 날짜 범위 조회
        List<DailyMealModel> findByUserIdAndDateRange(
                        @Param("userId") Long userId,
                        @Param("startDate") LocalDate startDate,
                        @Param("endDate") LocalDate endDate);

        // 생성
        int insert(DailyMealModel dailyMeal);

        // 수정
        int update(DailyMealModel dailyMeal);

        // 삭제
        int delete(@Param("id") Long id);

        // DailyLog ID로 삭제
        int deleteByDailyLogId(@Param("dailyLogId") Long dailyLogId);
}
