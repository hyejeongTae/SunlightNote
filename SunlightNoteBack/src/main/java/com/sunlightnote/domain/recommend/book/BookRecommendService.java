package com.sunlightnote.domain.recommend.book;

import com.sunlightnote.domain.recommend.RecommendResponseDto;

public interface BookRecommendService {

    /**
     * 바람 타입(잠) 메인캐릭터 유저에게 책 추천 생성
     * - 최근 dailyLog 코멘트를 기반으로 키워드 추출
     * - 도서 검색 API로 책 검색
     * - 필요 시 AI로 최종 도서 1권 선택 + 소개 문구 생성
     */
    RecommendResponseDto recommendBookFromDailyLog(Long userId);

}
