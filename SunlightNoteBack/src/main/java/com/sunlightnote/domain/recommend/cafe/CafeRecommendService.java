package com.sunlightnote.domain.recommend.cafe;

import com.sunlightnote.domain.recommend.RecommendResponseDto;

public interface CafeRecommendService {

    /**
     * 물 타입(카페) 메인캐릭터 유저에게 카페 추천 생성
     * - lat/lng 기준으로 카카오 로컬 API로 인근 카페 검색
     * - 후보 중 하나를 선정하고, 대표 메뉴/특징은 AI가 설명
     */
    RecommendResponseDto recommend(Long userId, Double lat, Double lng);

}
