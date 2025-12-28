package com.sunlightnote.domain.dailymeal.food;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * DailyMealFood DAO (개별 음식)
 */
@Mapper
public interface DailyMealFoodDao {

    // 조회
    DailyMealFoodModel selectById(@Param("id") Long id);

    List<DailyMealFoodModel> selectByDailyMealId(@Param("dailyMealId") Long dailyMealId);

    // 생성
    int insert(DailyMealFoodModel food);

    // 수정
    int update(DailyMealFoodModel food);

    // 삭제
    int delete(@Param("id") Long id);

    // 식사의 모든 음식 삭제
    int deleteByDailyMealId(@Param("dailyMealId") Long dailyMealId);
}
