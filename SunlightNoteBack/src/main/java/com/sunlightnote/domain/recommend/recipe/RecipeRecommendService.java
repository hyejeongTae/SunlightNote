package com.sunlightnote.domain.recommend.recipe;

import com.sunlightnote.domain.recommend.RecommendResponseDto;

public interface RecipeRecommendService {

    /**
     * 흙 타입(식단) 메인캐릭터 유저에게 레시피 추천 생성
     * - 최근 식단 데이터를 AI에 전달해 dishName/searchQuery/cookTime 도출
     * - YouTube API로 레시피 영상 검색
     * - 필요 시 AI가 최종 영상 1개 선택 + 설명
     */
    RecommendResponseDto recommend(Long userId);

}
