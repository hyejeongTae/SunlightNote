package com.sunlightnote.external.ai;

import com.sunlightnote.domain.dailylog.DailyLogModel;
import com.sunlightnote.domain.monthlysummary.MonthlySummaryModel;

public interface AiService {

    /**
     * DailyLog 데이터를 기반 한 줄 요약 생성
     *
     * @param dailyLog      일일 건강 로그 데이터
     * @param characterType 캐릭터 말투 타입 (wind, water, grass, earth)
     * @return 40자 이내의 중립적인 하루 요약 문장
     */
    String generateCommentShort(DailyLogModel dailyLog, String characterType);

    /**
     * DailyLog 데이터를 기반 캐릭터 타입 기반 말투 코멘트 생성
     *
     * @param dailyLog      일일 건강 로그 데이터
     * @param characterType 캐릭터 말투 타입 (wind, water, grass, earth)
     * @return 3~5줄의 캐릭터 말투로 작성 응원 메시지
     */
    String generateDailySummary(DailyLogModel dailyLog, String characterType);

    /**
     * 산책로 하이라이트 문구 생성
     *
     * @param trailName       산책로 이름
     * @param region          지역
     * @param characterType   캐릭터 타입 (grass)
     * @param dailyLogSummary 오늘의 일지 요약 내용 (감정, 날씨 등)
     * @return 2~3줄의 산책로 추천 설명 (캐릭터 말투 반영)
     */
    String generateTrailHighlight(String trailName, String region, String characterType, String dailyLogSummary);

    /**
     * 카페 추천 (물 캐릭터)
     * 
     * @param cafesInfo       주변 카페 후보들의 정보 요약 문자열
     * @param dailyLogSummary 오늘의 일지 요약 내용 (감정, 날씨 등)
     * @return JSON 형태의 추천 결과 (이름, 이유, 대표메뉴 등)
     */
    String recommendBestCafe(String cafesInfo, String dailyLogSummary);

    /**
     * 레시피 키워드 추출 (흙 캐릭터)
     * 
     * @param dailyLogSummary 일일 요약 (분석된 텍스트)
     * @param mealDetails     최근 식단 목록
     * @return JSON 형태 (dishName, searchQuery, cookTimeMin)
     */
    String getRecipeKeyword(String dailyLogSummary, java.util.List<String> mealDetails);

    /**
     * 최적의 레시피 영상 선택 (흙 캐릭터)
     * 
     * @param videos        검색된 유튜브 영상 후보군
     * @param characterType 캐릭터 타입 (earth)
     * @return JSON 형태 (videoId, comment)
     */
    String pickBestRecipeVideo(java.util.List<com.sunlightnote.external.youtube.YoutubeVideoDto> videos,
            String characterType);

    /**
     * monthly 요약 문구 생성
     *
     * @param monthlyType   monthly결과에 의한 감정 타입 (NO_DATA, INSUFFICIENT_DATA, STRONG,
     *                      POINT)
     * @param characterType 캐릭터 말투 타입 (wind, water, grass, earth)
     * @return 3~5줄의 캐릭터 말투로 작성된 월간 요약 메시지
     */
    String generateMonthlySummary(String monthlyType, String characterType);
}
