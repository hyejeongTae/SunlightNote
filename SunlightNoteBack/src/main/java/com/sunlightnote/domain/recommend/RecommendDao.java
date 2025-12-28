package com.sunlightnote.domain.recommend;

import java.time.LocalDate;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface RecommendDao {

        /**
         * userId + date 로 추천 조회 (단일)
         */
        RecommendModel selectByUserIdAndDate(
                        @Param("userId") Long userId,
                        @Param("date") LocalDate date);

        /**
         * userId + date 로 모든 추천 조회 (4가지 타입 모두)
         */
        java.util.List<RecommendModel> selectAllByUserIdAndDate(
                        @Param("userId") Long userId,
                        @Param("date") LocalDate date);

        /**
         * daily_log_id 로 추천 조회
         */
        List<RecommendModel> selectAllByDailyLogId(@Param("dailyLogId") Long dailyLogId);

        /*
         * daily_log_id 로 추천 삭제
         */
        int deleteByDailyLogId(@Param("dailyLogId") Long dailyLogId);

        /**
         * 신규 추천 저장
         */
        int insert(RecommendModel model);

        /**
         * 추천 내용 업데이트 (payload 갱신 등)
         */
        int update(RecommendModel model);

        /**
         * 특정 기간 내 특정 캐릭터 타입의 추천 조회 (중복 방지용)
         */
        List<RecommendModel> selectRecentByUserIdAndType(
                        @Param("userId") Long userId,
                        @Param("characterType") String characterType,
                        @Param("startDate") LocalDate startDate,
                        @Param("endDate") LocalDate endDate);

}
