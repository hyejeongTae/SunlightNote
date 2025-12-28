package com.sunlightnote.domain.recommend;

import java.time.LocalDate;
import java.util.List;

import com.sunlightnote.domain.recommend.type.CharacterType;

public interface RecommendService {

    // 오늘의 취미 추천 생성 (메인 캐릭터 타입 1개만)
    RecommendResponseDto getTodayRecommendation(Long userId, Double lat, Double lng);

    // 오늘의 취미 추천 생성 (4가지 타입 모두)
    java.util.List<RecommendResponseDto> getAllTodayRecommendations(Long userId, Double lat, Double lng);

    // 해당 날짜의 취미 추천 조회 (단일 타입)
    List<RecommendResponseDto> getRecommendationsByDailyLogId(Long userId, Long dailyLogId);

    // 특정 날짜 추천 조회 (여러 타입) (생성 금지: 저장된 것만 반환)
    List<RecommendResponseDto> getRecommendationsByDate(Long userId, LocalDate date);

    // 특정 날짜 추천 삭제
    void deleteRecommendByDailyLogId(Long dailyLogId);

    // 캐릭터 타입에 따라 분기해서 각 타입별 Service 호출
    RecommendResponseDto createRecommendation(Long userId, LocalDate date, Long dailyLogId,
            Double lat, Double lng);

    // 오늘의 취미 추천 저장
    void saveRecommendation(Long userId, Long dailyLogId, LocalDate date, RecommendResponseDto dto);

    // 추천 모델을 dto로 변환
    RecommendResponseDto toDto(RecommendModel model);

    // 사용자의 메인 캐릭터 타입 조회
    CharacterType findMainCharacterType(Long userId);
}
