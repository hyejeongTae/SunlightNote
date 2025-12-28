package com.sunlightnote.domain.recommend.cafe;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.json.JSONObject;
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
import com.sunlightnote.external.search.NaverBlogSearchClient;
import com.sunlightnote.external.search.NaverBlogSearchResponse;

@Service
public class CafeRecommendServiceImpl implements CafeRecommendService {

    private final LocalClient localClient;
    private final NaverBlogSearchClient naverBlogSearchClient;
    private final AiService aiService;
    private final DailyLogService dailyLogService;
    private final RecommendDao recommendDao;

    public CafeRecommendServiceImpl(LocalClient localClient, NaverBlogSearchClient naverBlogSearchClient,
            AiService aiService, DailyLogService dailyLogService, RecommendDao recommendDao) {
        this.localClient = localClient;
        this.naverBlogSearchClient = naverBlogSearchClient;
        this.aiService = aiService;
        this.dailyLogService = dailyLogService;
        this.recommendDao = recommendDao;
    }

    @Override
    public RecommendResponseDto recommend(Long userId, Double lat, Double lng) {

        // 1. 주변 카페 검색
        LocalRequest request = new LocalRequest();
        request.setX(lng);
        request.setY(lat);
        request.setRadius(10000);
        request.setSort("distance");
        request.setSize(20);
        request.setQuery("카페");

        LocalResponse localResponse = localClient.searchPlaces(request);

        if (localResponse == null || localResponse.getDocuments() == null || localResponse.getDocuments().isEmpty()) {
            return createFallbackDefaultDto();
        }

        List<LocalResponse.Document> documents = localResponse.getDocuments();

        // 🔥 블로그 정보가 수집된 카페만 모아두는 후보 리스트
        List<LocalResponse.Document> filteredCandidates = new ArrayList<>();

        StringBuilder candidatesInfo = new StringBuilder();

        for (LocalResponse.Document place : documents) {

            String cafeName = place.getPlaceName();
            String address = place.getRoadAddressName() != null ? place.getRoadAddressName() : place.getAddressName();

            boolean blogFound = false; // 블로그 정보 수집 여부 체크

            candidatesInfo.append("--------------------------------------------------\n");
            candidatesInfo.append("카페명: ").append(cafeName).append("\n");
            candidatesInfo.append("주소: ").append(address).append("\n");
            candidatesInfo.append("카카오맵 URL: ").append(place.getPlaceUrl()).append("\n");

            System.out.println("Processing Cafe Candidate: " + cafeName);

            // 2. 블로그 검색
            try {
                String query = cafeName + " 메뉴 분위기";
                NaverBlogSearchResponse blogResponse = naverBlogSearchClient.searchBlog(query, 3);

                if (blogResponse != null && blogResponse.getItems() != null && !blogResponse.getItems().isEmpty()) {
                    blogFound = true;
                    candidatesInfo.append("블로그 리뷰 요약:\n");

                    for (NaverBlogSearchResponse.Item blog : blogResponse.getItems()) {
                        String snippet = blog.getDescription().replaceAll("<[^>]*>", " ");
                        candidatesInfo.append("- ").append(snippet).append("\n");
                    }
                }
            } catch (Exception ignored) {
            }

            // 🔥 블로그 데이터가 있다면 후보 리스트에 추가
            if (blogFound) {
                System.out.println(">> Blog Found for: " + cafeName);
                filteredCandidates.add(place);
            } else {
                System.out.println("[CafeRecommend] 블로그 정보 없음 → 후보 제외: " + cafeName);
            }
        }

        // 🔥 필터링 후 후보가 없으면 fallback 처리
        if (filteredCandidates.isEmpty()) {
            System.out.println("[CafeRecommend] 유효한 후보가 없어 fallback 추천 반환");
            return createFallbackDefaultDto();
        }

        // 2-2. 최근 15일간 추천한 카페 제외
        Set<String> recentCafeNames = getRecentRecommendedCafeNames(userId);
        List<LocalResponse.Document> finalFilteredCandidates = new ArrayList<>();

        for (LocalResponse.Document cafe : filteredCandidates) {
            if (!recentCafeNames.contains(cafe.getPlaceName())) {
                finalFilteredCandidates.add(cafe);
            } else {
                System.out.println("[CafeRecommend] 최근 추천 제외: " + cafe.getPlaceName());
            }
        }

        // 모두 제외된 경우: 가장 오래된 추천 재사용
        if (finalFilteredCandidates.isEmpty()) {
            System.out.println("[CafeRecommend] 모든 후보가 최근 추천됨 → 가장 오래된 추천 재사용");
            return getOldestRecommendedCafe(userId);
        }

        // 🔥 candidatesInfo를 filtered 리스트 기준으로 다시 구성할 수도 있음(선택)
        // AI 정확도 위해 필터링된 후보들만 넘기는 것이 좋음
        StringBuilder finalCandidatesInfo = new StringBuilder();
        for (LocalResponse.Document place : finalFilteredCandidates) {
            finalCandidatesInfo.append("카페명: ").append(place.getPlaceName()).append("\n");
            finalCandidatesInfo.append("주소: ").append(place.getAddressName()).append("\n");
            finalCandidatesInfo.append("카카오맵 URL: ").append(place.getPlaceUrl()).append("\n");
            finalCandidatesInfo.append("--------------------------------------------------\n");
        }

        // 3. 오늘 일지 조회 (Context 반영)
        String dailyLogSummary = "없음";
        try {
            DailyLogResponseDto todayLog = dailyLogService.getDailyLog(userId, LocalDate.now());
            if (todayLog != null) {
                dailyLogSummary = String.format("기분: %s, 내용: %s",
                        todayLog.getEmotion() != null ? todayLog.getEmotion() : "알 수 없음",
                        todayLog.getComment() != null ? todayLog.getComment() : "내용 없음");
            }
        } catch (Exception e) {
            System.err.println("Failed to fetch daily log for cafe recommendation context: " + e.getMessage());
        }

        // 4. AI에게 넘기기
        System.out.println("Sending to AI with " + filteredCandidates.size() + " candidates.");
        String resultJson = aiService.recommendBestCafe(finalCandidatesInfo.toString(), dailyLogSummary);
        System.out.println("AI Response: " + resultJson);

        if (resultJson == null) {
            // 첫 번째 정상 후보 반환
            System.out.println("AI Response is null. Using first candidate default.");
            return createDefaultDto(filteredCandidates.get(0));
        }

        // 4. JSON 파싱 및 후보 매칭
        try {
            JSONObject json = new JSONObject(resultJson);
            String bestCafeName = json.getString("cafeName");
            String signatureMenu = json.optString("signatureMenu", "커피");

            // intro(객관적 설명) 및 comment(캐릭터 추천멘트) 파싱
            String intro = json.optString("intro", json.optString("highlight", "조용하고 아늑한 분위기의 카페입니다."));
            String comment = json.optString("comment", "이곳에서 따뜻한 차 한 잔 어때요? 마음이 편안해질 거예요.");

            // 🔍 필터링된 후보 중에서만 매칭
            LocalResponse.Document matched = filteredCandidates.stream()
                    .filter(d -> d.getPlaceName().contains(bestCafeName) || bestCafeName.contains(d.getPlaceName()))
                    .findFirst()
                    .orElse(filteredCandidates.get(0));

            CafeDto cafeDto = new CafeDto();
            cafeDto.setName(matched.getPlaceName());
            cafeDto.setRegion(extractRegion(matched.getAddressName()));

            String validAddress = (matched.getRoadAddressName() != null && !matched.getRoadAddressName().isBlank())
                    ? matched.getRoadAddressName()
                    : matched.getAddressName();
            cafeDto.setAddress(validAddress);
            cafeDto.setSignatureMenu(signatureMenu);
            cafeDto.setHighlight(intro); // 객관적 설명 저장
            cafeDto.setUrl(matched.getPlaceUrl());
            // 위도, 경도 추가 설정 (이전 Step에서 추가했던 로직 유지 위함, fromCafe에서 처리되면 생략 가능하지만 명시적 DTO생성시 값
            // 있으면 좋음 - fromCafe에서 setLatitude사용함)
            cafeDto.setLatitude(Double.parseDouble(matched.getY()));
            cafeDto.setLongitude(Double.parseDouble(matched.getX()));

            RecommendResponseDto dto = RecommendResponseDto.fromCafe(CharacterType.water, cafeDto);
            dto.setRecommendationComment(comment); // 캐릭터 멘트 저장
            return dto;

        } catch (Exception e) {
            System.out.println("Exception during AI JSON parsing or matching: " + e.getMessage());
            e.printStackTrace();
            return createDefaultDto(filteredCandidates.get(0));
        }
    }

    private RecommendResponseDto createDefaultDto(LocalResponse.Document place) {
        CafeDto cafeDto = new CafeDto();
        cafeDto.setName(place.getPlaceName());
        cafeDto.setRegion(extractRegion(place.getAddressName()));
        cafeDto.setAddress(place.getRoadAddressName());
        cafeDto.setSignatureMenu("커피");
        cafeDto.setHighlight("조용하고 아늑한 분위기의 카페입니다.");
        cafeDto.setUrl(place.getPlaceUrl());
        RecommendResponseDto dto = RecommendResponseDto.fromCafe(CharacterType.water, cafeDto);
        dto.setRecommendationComment("이곳에서 편안한 시간을 보내보세요 타박타박~");
        return dto;
    }

    private RecommendResponseDto createFallbackDefaultDto() {
        CafeDto cafeDto = new CafeDto();
        cafeDto.setName("바나프레소 테헤란로점");
        cafeDto.setRegion("서울 강남구");
        cafeDto.setAddress("서울 강남구 테헤란로 208");
        cafeDto.setSignatureMenu("아메리카노");
        cafeDto.setHighlight("공부하거나 작업하기 좋은 조용한 카페입니다.");
        cafeDto.setUrl("https://place.map.kakao.com/1372855768");
        RecommendResponseDto dto = RecommendResponseDto.fromCafe(CharacterType.water, cafeDto);
        dto.setRecommendationComment("오늘은 가까운 곳에서 편하게 쉬어보는 건 어떨까요?");
        return dto;
    }

    private String extractRegion(String fullAddress) {
        if (fullAddress == null)
            return "서울";
        String[] parts = fullAddress.split(" ");
        if (parts.length >= 2) {
            return parts[0] + " " + parts[1];
        }
        return fullAddress;
    }

    /**
     * 최근 15일간 추천한 카페명 조회
     */
    private Set<String> getRecentRecommendedCafeNames(Long userId) {
        LocalDate endDate = LocalDate.now().minusDays(1); // 오늘 제외
        LocalDate startDate = endDate.minusDays(14); // 15일간

        List<RecommendModel> recentRecommends = recommendDao.selectRecentByUserIdAndType(
                userId, CharacterType.water.getValue(), startDate, endDate);

        Set<String> cafeNames = new HashSet<>();
        for (RecommendModel model : recentRecommends) {
            try {
                JSONObject json = new JSONObject(model.getPayloadJson());
                String name = json.optString("cafeName");
                if (name != null && !name.isEmpty()) {
                    cafeNames.add(name);
                }
            } catch (Exception e) {
                // JSON 파싱 실패 시 무시
            }
        }
        return cafeNames;
    }

    /**
     * 가장 오래된 추천을 재사용 (fallback)
     */
    private RecommendResponseDto getOldestRecommendedCafe(Long userId) {
        LocalDate endDate = LocalDate.now().minusDays(1);
        LocalDate startDate = endDate.minusDays(14);

        List<RecommendModel> recentRecommends = recommendDao.selectRecentByUserIdAndType(
                userId, CharacterType.water.getValue(), startDate, endDate);

        if (recentRecommends.isEmpty()) {
            return createFallbackDefaultDto();
        }

        // 가장 오래된 것 (ORDER BY date ASC로 첫 번째)
        RecommendModel oldest = recentRecommends.get(0);
        try {
            JSONObject json = new JSONObject(oldest.getPayloadJson());

            // JSON에서 카페 정보 추출
            CafeDto cafeDto = new CafeDto();
            cafeDto.setName(json.optString("cafeName", "카페"));
            cafeDto.setRegion(json.optString("cafeRegion", "서울"));
            cafeDto.setAddress(json.optString("cafeAddress", ""));
            cafeDto.setSignatureMenu(json.optString("cafeSignatureMenu", "커피"));
            cafeDto.setHighlight(json.optString("cafeHighlight", ""));
            cafeDto.setUrl(json.optString("cafeUrl", ""));

            RecommendResponseDto dto = RecommendResponseDto.fromCafe(CharacterType.water, cafeDto);
            dto.setRecommendationComment(json.optString("recommendationComment", "편하게 쉬어가세요"));
            return dto;
        } catch (Exception e) {
            return createFallbackDefaultDto();
        }
    }
}
