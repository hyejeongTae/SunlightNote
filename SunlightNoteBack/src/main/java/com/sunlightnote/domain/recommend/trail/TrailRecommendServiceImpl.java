package com.sunlightnote.domain.recommend.trail;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.json.JSONObject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

import com.sunlightnote.domain.dailylog.DailyLogService;
import com.sunlightnote.domain.dailylog.DailyLogResponseDto;
import com.sunlightnote.domain.recommend.RecommendDao;
import com.sunlightnote.domain.recommend.RecommendModel;
import com.sunlightnote.domain.recommend.RecommendResponseDto;
import com.sunlightnote.domain.recommend.type.CharacterType;
import com.sunlightnote.external.ai.AiService;
import com.sunlightnote.external.local.LocalClient;
import com.sunlightnote.external.local.LocalRequest;
import com.sunlightnote.external.local.LocalResponse;
import com.sunlightnote.global.util.DistanceCalculator;

@Service
public class TrailRecommendServiceImpl implements TrailRecommendService {

    private static final Logger logger = LoggerFactory.getLogger(TrailRecommendServiceImpl.class);

    // 거리 필터링 상수
    private static final double R_MIN_KM = 0.7; // 최소 거리 (너무 가까운 곳 제외)
    private static final double R_MAX_KM = 10.0; // 최대 검색 반경
    private static final int R_MAX_METERS = 10000; // API 요청용 (미터)

    // 검색 키워드 우선순위
    private static final String[] SEARCH_KEYWORDS = { "공원", "산책로", "둘레길" };

    // 최소 후보 개수
    private static final int MIN_CANDIDATES = 3;

    private final LocalClient localClient;
    private final AiService aiService;
    private final DailyLogService dailyLogService;
    private final RecommendDao recommendDao;

    public TrailRecommendServiceImpl(LocalClient localClient, AiService aiService, DailyLogService dailyLogService,
            RecommendDao recommendDao) {
        this.localClient = localClient;
        this.aiService = aiService;
        this.dailyLogService = dailyLogService;
        this.recommendDao = recommendDao;
    }

    @Override
    public RecommendResponseDto recommend(Long userId, Double lat, Double lng) {
        // 1. 파라미터 검증
        if (lat == null || lng == null) {
            throw new IllegalArgumentException("산책로 추천에는 위도/경도가 필요합니다.");
        }

        logger.info("[산책로 추천 시작] userId: {}, lat: {}, lng: {}", userId, lat, lng);

        // 2. 다단계 키워드 검색으로 후보 수집
        List<LocalResponse.Document> candidates = searchWithMultipleKeywords(lat, lng);

        if (candidates.isEmpty()) {
            logger.warn("[산책로 추천 실패] 검색 결과 없음");
            throw new IllegalStateException("추천할 산책로를 찾지 못했습니다.");
        }

        // 3. 거리 계산 및 필터링 (R_MIN ~ R_MAX)
        List<ScoredPlace> filteredPlaces = filterByDistance(candidates, lat, lng);

        if (filteredPlaces.isEmpty()) {
            logger.warn("[산책로 추천 실패] 거리 필터링 후 결과 없음 (R_MIN: {}km, R_MAX: {}km)",
                    R_MIN_KM, R_MAX_KM);
            throw new IllegalStateException("적절한 거리의 산책로를 찾지 못했습니다.");
        }

        // 4. 스코어링 및 정렬
        List<ScoredPlace> scoredPlaces = scoreAndSort(filteredPlaces, lat, lng);

        // 4-2. 최근 15일간 추천한 산책로 제외
        Set<String> recentTrailNames = getRecentRecommendedTrailNames(userId);
        List<ScoredPlace> finalScoredPlaces = new ArrayList<>();

        for (ScoredPlace sp : scoredPlaces) {
            if (!recentTrailNames.contains(sp.place.getPlaceName())) {
                finalScoredPlaces.add(sp);
            } else {
                logger.info("[TrailRecommend] 최근 추천 제외: {}", sp.place.getPlaceName());
            }
        }

        // 모두 제외된 경우: 가장 오래된 추천 재사용
        if (finalScoredPlaces.isEmpty()) {
            logger.info("[TrailRecommend] 모든 후보가 최근 추천됨 → 가장 오래된 추천 재사용");
            return getOldestRecommendedTrail(userId);
        }

        // 5. 최상위 장소 선택
        ScoredPlace best = finalScoredPlaces.get(0);
        logger.info("[산책로 선택] name: {}, score: {}",
                best.place.getPlaceName(), best.score);

        // 6. AI로 하이라이트 생성
        // 6. AI로 하이라이트 생성 (intro, comment 분리된 JSON 반환)
        String region = extractRegion(best.place.getAddressName());

        // 오늘 일지 조회 (Context 반영)
        String dailyLogSummary = "없음";
        try {
            DailyLogResponseDto todayLog = dailyLogService.getDailyLog(userId, LocalDate.now());
            if (todayLog != null) {
                dailyLogSummary = String.format("기분: %s, 내용: %s",
                        todayLog.getEmotion() != null ? todayLog.getEmotion() : "알 수 없음",
                        todayLog.getComment() != null ? todayLog.getComment() : "내용 없음");
            }
        } catch (Exception e) {
            logger.warn("Failed to fetch daily log for trail recommendation context", e);
        }

        String highlightJson = aiService.generateTrailHighlight(
                best.place.getPlaceName(),
                region,
                "grass",
                dailyLogSummary);

        String intro = "";
        String comment = "";
        try {
            JSONObject json = new JSONObject(highlightJson);
            intro = json.optString("intro", best.place.getPlaceName() + "은(는) 산책하기 좋은 곳이에요.");
            comment = json.optString("comment", "같이 걸으면서 이야기하면 정말 좋겠다! 🌿");
        } catch (Exception e) {
            logger.error("Failed to parse trail highlight JSON", e);
            intro = best.place.getPlaceName() + "은(는) 산책하기 좋은 곳이에요.";
            comment = "같이 걸으면서 이야기하면 정말 좋겠다! 🌿";
        }

        // 7. TrailDto 생성
        TrailDto trailDto = new TrailDto(
                null, // id는 null (DB에 저장되지 않음)
                best.place.getPlaceName(),
                region,
                (best.place.getRoadAddressName() != null && !best.place.getRoadAddressName().isBlank())
                        ? best.place.getRoadAddressName()
                        : best.place.getAddressName(),
                Double.parseDouble(best.place.getY()),
                Double.parseDouble(best.place.getX()),
                best.score,
                intro); // 여기에는 'intro' (객관적 설명) 저장

        // 8. RecommendResponseDto로 변환
        RecommendResponseDto dto = RecommendResponseDto.fromTrail(CharacterType.grass, trailDto);
        dto.setRecommendationComment(comment); // 여기에는 'comment' (캐릭터 말투) 저장
        return dto;
    }

    /**
     * 다단계 키워드로 검색하여 충분한 후보 수집
     */
    private List<LocalResponse.Document> searchWithMultipleKeywords(Double lat, Double lng) {
        List<LocalResponse.Document> allCandidates = new ArrayList<>();

        for (String keyword : SEARCH_KEYWORDS) {
            logger.info("[산책로 검색] keyword: {}, radius: {}m", keyword, R_MAX_METERS);

            LocalRequest request = new LocalRequest(lat, lng, R_MAX_METERS, keyword);
            request.setSort("distance"); // 거리순 정렬
            request.setSize(15);

            LocalResponse response = localClient.searchPlaces(request);

            if (response != null && response.getDocuments() != null) {
                allCandidates.addAll(response.getDocuments());
                logger.info("[검색 결과] keyword: {}, count: {}", keyword, response.getDocuments().size());
            }

            // 충분한 후보가 모이면 중단
            if (allCandidates.size() >= MIN_CANDIDATES * 3) {
                break;
            }
        }

        // 중복 제거 (같은 place_id)
        return allCandidates.stream()
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * 거리 계산 및 R_MIN ~ R_MAX 필터링
     */
    private List<ScoredPlace> filterByDistance(List<LocalResponse.Document> places, Double userLat, Double userLng) {
        List<ScoredPlace> filtered = new ArrayList<>();

        for (LocalResponse.Document place : places) {
            try {
                double placeLat = Double.parseDouble(place.getY());
                double placeLng = Double.parseDouble(place.getX());

                double distanceKm = DistanceCalculator.calculateDistance(
                        userLat, userLng, placeLat, placeLng);

                // R_MIN ~ R_MAX 범위 체크
                if (DistanceCalculator.isWithinRange(distanceKm, R_MIN_KM, R_MAX_KM)) {
                    filtered.add(new ScoredPlace(place, distanceKm, 0.0));
                }
            } catch (NumberFormatException e) {
                logger.warn("[좌표 파싱 실패] place: {}", place.getPlaceName());
            }
        }

        logger.info("[거리 필터링 완료] 전체: {}, 필터링 후: {}", places.size(), filtered.size());
        return filtered;
    }

    /**
     * 스코어링 알고리즘 적용 및 정렬
     */
    private List<ScoredPlace> scoreAndSort(List<ScoredPlace> places, Double userLat, Double userLng) {
        for (ScoredPlace sp : places) {
            sp.score = calculateScore(sp.place, sp.distanceKm);
        }

        return places.stream()
                .sorted(Comparator.comparingDouble((ScoredPlace sp) -> sp.score).reversed())
                .limit(5) // 상위 5개만
                .collect(Collectors.toList());
    }

    /**
     * 스코어 계산
     * - 거리 점수 (40%)
     * - 카테고리 점수 (30%)
     * - 환경 점수 (30%)
     */
    private double calculateScore(LocalResponse.Document place, double distanceKm) {
        double distanceScore = calculateDistanceScore(distanceKm);
        double categoryScore = calculateCategoryScore(place.getCategoryName());
        double environmentScore = calculateEnvironmentScore(place);

        return (distanceScore * 0.4) + (categoryScore * 0.3) + (environmentScore * 0.3);
    }

    /**
     * 거리 점수 계산
     * 이상적인 거리: 2~3km → 100점
     * R_MIN(0.7km) 또는 R_MAX(7km)에 가까울수록 점수 하락
     */
    private double calculateDistanceScore(double distanceKm) {
        double idealMin = 2.0;
        double idealMax = 3.0;

        if (distanceKm >= idealMin && distanceKm <= idealMax) {
            return 100.0; // 최적 거리
        } else if (distanceKm < idealMin) {
            // 너무 가까움: 0.7km → 50점, 2km → 100점
            return 50.0 + ((distanceKm - R_MIN_KM) / (idealMin - R_MIN_KM)) * 50.0;
        } else {
            // 너무 멈: 3km → 100점, 7km → 30점
            return 100.0 - ((distanceKm - idealMax) / (R_MAX_KM - idealMax)) * 70.0;
        }
    }

    /**
     * 카테고리 점수 계산
     * "공원", "산", "산책", "자연" 등 키워드 포함 시 높은 점수
     */
    private double calculateCategoryScore(String categoryName) {
        if (categoryName == null || categoryName.isEmpty()) {
            return 50.0;
        }

        categoryName = categoryName.toLowerCase();

        if (categoryName.contains("공원") || categoryName.contains("park")) {
            return 100.0;
        } else if (categoryName.contains("산") || categoryName.contains("mountain")) {
            return 90.0;
        } else if (categoryName.contains("관광") || categoryName.contains("명소")) {
            return 80.0;
        } else if (categoryName.contains("문화") || categoryName.contains("관")) {
            return 70.0;
        } else {
            return 50.0;
        }
    }

    /**
     * 환경 점수 계산
     * 장소명에 자연 관련 키워드 포함 시 가산점
     */
    private double calculateEnvironmentScore(LocalResponse.Document place) {
        String name = place.getPlaceName().toLowerCase();
        double score = 60.0; // 기본 점수

        if (name.contains("공원") || name.contains("park")) {
            score += 20.0;
        }
        if (name.contains("산") || name.contains("숲")) {
            score += 15.0;
        }
        if (name.contains("강") || name.contains("river") || name.contains("호수")) {
            score += 15.0;
        }
        if (name.contains("길") || name.contains("로드") || name.contains("trail")) {
            score += 10.0;
        }

        return Math.min(score, 100.0); // 최대 100점
    }

    /**
     * 주소에서 지역(구/동) 추출
     */
    private String extractRegion(String address) {
        if (address == null || address.isEmpty()) {
            return "근처";
        }

        // "서울 강남구 삼성동" → "서울 강남구"
        String[] parts = address.split(" ");
        if (parts.length >= 2) {
            return parts[0] + " " + parts[1];
        }
        return parts[0];
    }

    /**
     * 점수가 매겨진 장소 정보
     */
    private static class ScoredPlace {
        LocalResponse.Document place;
        double distanceKm;
        double score;

        ScoredPlace(LocalResponse.Document place, double distanceKm, double score) {
            this.place = place;
            this.distanceKm = distanceKm;
            this.score = score;
        }
    }

    /**
     * 최근 15일간 추천한 산책로명 조회
     */
    private Set<String> getRecentRecommendedTrailNames(Long userId) {
        LocalDate endDate = LocalDate.now().minusDays(1); // 오늘 제외
        LocalDate startDate = endDate.minusDays(14); // 15일간

        List<RecommendModel> recentRecommends = recommendDao.selectRecentByUserIdAndType(
                userId, CharacterType.grass.getValue(), startDate, endDate);

        Set<String> trailNames = new HashSet<>();
        for (RecommendModel model : recentRecommends) {
            try {
                JSONObject json = new JSONObject(model.getPayloadJson());
                String name = json.optString("trailName");
                if (name != null && !name.isEmpty()) {
                    trailNames.add(name);
                }
            } catch (Exception e) {
                // JSON 파싱 실패 시 무시
            }
        }
        return trailNames;
    }

    /**
     * 가장 오래된 추천을 재사용 (fallback)
     */
    private RecommendResponseDto getOldestRecommendedTrail(Long userId) {
        LocalDate endDate = LocalDate.now().minusDays(1);
        LocalDate startDate = endDate.minusDays(14);

        List<RecommendModel> recentRecommends = recommendDao.selectRecentByUserIdAndType(
                userId, CharacterType.grass.getValue(), startDate, endDate);

        if (recentRecommends.isEmpty()) {
            throw new IllegalStateException("적절한 거리의 산책로를 찾지 못했습니다.");
        }

        // 가장 오래된 것 (ORDER BY date ASC로 첫 번째)
        RecommendModel oldest = recentRecommends.get(0);
        try {
            JSONObject json = new JSONObject(oldest.getPayloadJson());

            // JSON에서 산책로 정보 추출
            TrailDto trailDto = new TrailDto(
                    null,
                    json.optString("trailName", "산책로"),
                    json.optString("trailRegion", "서울"),
                    json.optString("trailAddress", ""),
                    json.optDouble("trailLatitude", 37.5665),
                    json.optDouble("trailLongitude", 126.9780),
                    json.optDouble("trailDifficultyScore", 0.5),
                    json.optString("trailHighlight", ""));

            RecommendResponseDto dto = RecommendResponseDto.fromTrail(CharacterType.grass, trailDto);
            dto.setRecommendationComment(json.optString("recommendationComment", "함께 산책해요!"));
            return dto;
        } catch (Exception e) {
            throw new IllegalStateException("적절한 거리의 산책로를 찾지 못했습니다.");
        }
    }
}
