package com.sunlightnote.domain.recommend;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sunlightnote.global.security.SecurityUtil;

@RestController
@RequestMapping("/api/recommend")
public class RecommendController {

    private final RecommendService recommendService;

    public RecommendController(RecommendService recommendService) {
        this.recommendService = recommendService;
    }

    /**
     * 오늘 날짜 기준 추천 조회
     * - 메인 캐릭터 타입에 따라 BOOK / CAFE / TRAIL / RECIPE 중 하나만 반환
     * - lat/lng는 카페/산책로 추천에서만 사용
     */
    @Transactional
    @GetMapping("/today")
    public ResponseEntity<RecommendResponseDto> getTodayRecommendation(
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lng) {

        Long userId = SecurityUtil.GetCurrentUserId();
        RecommendResponseDto dto = recommendService.getTodayRecommendation(userId, lat, lng);
        return ResponseEntity.ok(dto);
    }

    /**
     * 오늘 날짜 기준 4가지 타입 추천 모두 조회
     * - 데일리로그 없으면 null 반환
     * - 4가지 타입: BOOK(wind), CAFE(water), TRAIL(grass), RECIPE(earth)
     * - lat/lng는 카페/산책로 추천에서만 사용
     */
    @Transactional
    @GetMapping("/today/all")
    public ResponseEntity<List<RecommendResponseDto>> getAllTodayRecommendations(
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lng) {

        Long userId = SecurityUtil.GetCurrentUserId();
        List<RecommendResponseDto> recommendations = recommendService.getAllTodayRecommendations(userId, lat, lng);
        return ResponseEntity.ok(recommendations);
    }

    /**
     * 특정 날짜 추천 조회 (생성 금지: 저장된 것만)
     * - 보유 타입이 늘어도 과거 추천을 재생성하지 않기 위한 엔드포인트
     * - date 형식: YYYY-MM-DD
     */
    @GetMapping("/date")
    public ResponseEntity<List<RecommendResponseDto>> getRecommendationsByDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        Long userId = SecurityUtil.GetCurrentUserId();
        List<RecommendResponseDto> result = recommendService.getRecommendationsByDate(userId, date);
        return ResponseEntity.ok(result);
    }

    /**
     * 특정 dailyLog 기준으로 추천 조회
     * - 해당 daily_log_id에 대한 추천이 이미 있으면 리스트로 반환
     * - 없으면 404 반환 (새로 생성하지 않음)
     */
    @GetMapping("/daily-logs/{dailyLogId}")
    public ResponseEntity<List<RecommendResponseDto>> getRecommendationsForDailyLog(
            @PathVariable("dailyLogId") Long dailyLogId) {

        Long userId = SecurityUtil.GetCurrentUserId();
        List<RecommendResponseDto> dtos = recommendService.getRecommendationsByDailyLogId(userId, dailyLogId);

        if (dtos == null || dtos.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(dtos);
    }
}