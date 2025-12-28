package com.sunlightnote.domain.recommend.trail;

import com.sunlightnote.domain.recommend.RecommendResponseDto;

public interface TrailRecommendService {

    /**
     * 풀 타입(산책) 메인캐릭터 유저에게 산책로 추천 생성
     * - lat/lng 기준으로 카카오 로컬 API로 공원/명소 검색
     * - 후보 중 하나 선정 후, 명소 포인트/산책 포인트는 AI가 설명
     */
    RecommendResponseDto recommend(Long userId, Double lat, Double lng);

}
