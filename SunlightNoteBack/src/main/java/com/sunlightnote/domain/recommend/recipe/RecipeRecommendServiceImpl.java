package com.sunlightnote.domain.recommend.recipe;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sunlightnote.domain.dailylog.DailyLogDao;
import com.sunlightnote.domain.dailylog.DailyLogModel;
import com.sunlightnote.domain.dailymeal.food.DailyMealFoodDao;
import com.sunlightnote.domain.dailymeal.food.DailyMealFoodModel;
import com.sunlightnote.domain.dailymeal.meal.DailyMealDao;
import com.sunlightnote.domain.dailymeal.meal.DailyMealModel;
import com.sunlightnote.domain.meal.MealDao;
import com.sunlightnote.domain.meal.MealDto;
import com.sunlightnote.domain.recommend.RecommendDao;
import com.sunlightnote.domain.recommend.RecommendModel;
import com.sunlightnote.domain.recommend.RecommendResponseDto;
import com.sunlightnote.domain.recommend.type.CharacterType;
import com.sunlightnote.external.ai.AiService;
import com.sunlightnote.external.youtube.YoutubeClient;
import com.sunlightnote.external.youtube.YoutubeVideoDto;

@Service
public class RecipeRecommendServiceImpl implements RecipeRecommendService {

    private static final Logger logger = LoggerFactory.getLogger(RecipeRecommendServiceImpl.class);

    private final DailyLogDao dailyLogDao;
    private final DailyMealDao dailyMealDao;
    private final DailyMealFoodDao dailyMealFoodDao;
    private final MealDao mealDao;
    private final AiService aiService;
    private final YoutubeClient youtubeClient;
    private final RecommendDao recommendDao;

    @Autowired
    public RecipeRecommendServiceImpl(DailyLogDao dailyLogDao, DailyMealDao dailyMealDao,
            DailyMealFoodDao dailyMealFoodDao,
            MealDao mealDao, AiService aiService, YoutubeClient youtubeClient, RecommendDao recommendDao) {
        this.dailyLogDao = dailyLogDao;
        this.dailyMealDao = dailyMealDao;
        this.dailyMealFoodDao = dailyMealFoodDao;
        this.mealDao = mealDao;
        this.aiService = aiService;
        this.youtubeClient = youtubeClient;
        this.recommendDao = recommendDao;
    }

    @Override
    public RecommendResponseDto recommend(Long userId) {
        try {
            // 1. 최근 2일(오늘, 어제) 데이터 조회
            LocalDate today = LocalDate.now();
            LocalDate yesterday = today.minusDays(1);

            List<DailyLogModel> logs = dailyLogDao.findByUserIdAndDateRange(userId, yesterday, today);
            List<DailyMealModel> meals = dailyMealDao.findByUserIdAndDateRange(userId, yesterday, today);

            // 2. 컨텍스트 구성 (일지 요약 + 식단 상세)
            StringBuilder dailyLogSummary = new StringBuilder();
            if (logs != null) {
                for (DailyLogModel log : logs) {
                    if (log.getDailySummary() != null) {
                        dailyLogSummary.append("[").append(log.getDate()).append("] ").append(log.getDailySummary())
                                .append(" ");
                    } else if (log.getComment() != null) {
                        dailyLogSummary.append("[").append(log.getDate()).append("] ").append(log.getComment())
                                .append(" ");
                    }
                }
            }

            List<String> mealDetails = new ArrayList<>();
            if (meals != null) {
                for (DailyMealModel meal : meals) {
                    List<DailyMealFoodModel> foods = dailyMealFoodDao.selectByDailyMealId(meal.getId());
                    if (foods != null) {
                        for (DailyMealFoodModel food : foods) {
                            String foodName = null;
                            if (food.getMealId() != null) {
                                MealDto m = mealDao.selectById(food.getMealId());
                                if (m != null)
                                    foodName = m.getName();
                            } else {
                                foodName = food.getCustomMeal();
                            }

                            if (foodName != null) {
                                mealDetails
                                        .add(String.format("[%s-%s] %s", meal.getDate(), meal.getMealType(), foodName));
                            }
                        }
                    }
                }
            }

            // 3. AI: 레시피 키워드 추출
            String keywordJson = aiService.getRecipeKeyword(dailyLogSummary.toString(), mealDetails);
            if (keywordJson == null) {
                logger.warn("Failed to get recipe keyword from AI");
                return null;
            }

            JSONObject keywordObj = new JSONObject(keywordJson);
            String searchQuery = keywordObj.optString("searchQuery", "간단한 건강 레시피");
            String dishName = keywordObj.optString("dishName", "오늘의 추천 요리");

            // 4. YouTube 검색
            List<YoutubeVideoDto> videos = youtubeClient.searchVideos(searchQuery);
            if (videos.isEmpty()) {
                logger.warn("No videos found using query: {}", searchQuery);
                // 기본 검색어로 재시도? 우선 생략
            }

            // 4-2. 최근 15일간 추천한 레시피(YouTube URL) 제외
            Set<String> recentUrls = getRecentRecommendedYoutubeUrls(userId);
            List<YoutubeVideoDto> finalFilteredVideos = new ArrayList<>();

            for (YoutubeVideoDto video : videos) {
                String videoUrl = "https://www.youtube.com/watch?v=" + video.getVideoId();
                if (!recentUrls.contains(videoUrl)) {
                    finalFilteredVideos.add(video);
                } else {
                    logger.info("[RecipeRecommend] 최근 추천 제외: {}", video.getTitle());
                }
            }

            // 모두 제외된 경우: 가장 오래된 추천 재사용
            if (finalFilteredVideos.isEmpty() && !videos.isEmpty()) {
                logger.info("[RecipeRecommend] 모든 후보가 최근 추천됨 → 가장 오래된 추천 재사용");
                return getOldestRecommendedRecipe(userId);
            }

            List<YoutubeVideoDto> videoPool = finalFilteredVideos.isEmpty() ? videos : finalFilteredVideos;

            // 5. AI: 최적 영상 선택
            String bestVideoJson = aiService.pickBestRecipeVideo(videoPool, "earth");
            if (bestVideoJson == null) {
                logger.warn("Failed to pick best video from AI");
                return null;
            }

            JSONObject bestVideoObj = new JSONObject(bestVideoJson);
            String selectedVideoId = bestVideoObj.optString("videoId"); // ID나 인덱스일 수 있음. 여기서는 ID라고 가정

            // intro와 comment 분리 파싱
            String intro = bestVideoObj.optString("intro", "간단하고 건강한 레시피 영상입니다.");
            String comment = bestVideoObj.optString("comment", "맛있게 드세요!");

            // videoId가 인덱스인 경우 처리 (옵션) - 지금은 AI가 ID를 반환하도록 프롬프트됨
            // 검증: videos 리스트에 있는 ID인지 확인
            YoutubeVideoDto selectedVideo = videoPool.stream()
                    .filter(v -> v.getVideoId().equals(selectedVideoId))
                    .findFirst()
                    .orElse(!videoPool.isEmpty() ? videoPool.get(0) : null);

            if (selectedVideo == null) {
                return null; // 영상이 없으면 추천 불가
            }

            // 6. 결과 반환
            RecipeDto recipeDto = RecipeDto.builder()
                    .name(dishName)
                    .shortDesc(intro) // 객관적 영상 설명
                    .cookTimeMin(keywordObj.optInt("cookTimeMin", 20))
                    .youtubeUrl("https://www.youtube.com/watch?v=" + selectedVideo.getVideoId())
                    .thumbnailUrl(selectedVideo.getThumbnailUrl())
                    .build();

            RecommendResponseDto dto = RecommendResponseDto.fromRecipe(
                    com.sunlightnote.domain.recommend.type.CharacterType.earth,
                    recipeDto);
            dto.setRecommendationComment(comment); // 캐릭터 말투 추천 멘트
            return dto;

        } catch (Exception e) {
            logger.error("Error during recipe recommendation", e);
            return null;
        }
    }

    /**
     * 최근 15일간 추천한 유튜브 URL 목록 조회
     */
    private Set<String> getRecentRecommendedYoutubeUrls(Long userId) {
        LocalDate endDate = LocalDate.now().minusDays(1);
        LocalDate startDate = endDate.minusDays(14);

        List<RecommendModel> recentRecommends = recommendDao.selectRecentByUserIdAndType(
                userId, CharacterType.earth.getValue(), startDate, endDate);

        Set<String> urls = new HashSet<>();
        for (RecommendModel model : recentRecommends) {
            try {
                JSONObject json = new JSONObject(model.getPayloadJson());
                String url = json.optString("youtubeUrl");
                if (url != null && !url.isEmpty()) {
                    urls.add(url);
                }
            } catch (Exception e) {
                // ignore
            }
        }
        return urls;
    }

    /**
     * 가장 오래된 레시피 추천을 재사용
     */
    private RecommendResponseDto getOldestRecommendedRecipe(Long userId) {
        LocalDate endDate = LocalDate.now().minusDays(1);
        LocalDate startDate = endDate.minusDays(14);

        List<RecommendModel> recentRecommends = recommendDao.selectRecentByUserIdAndType(
                userId, CharacterType.earth.getValue(), startDate, endDate);

        if (recentRecommends.isEmpty()) {
            return null;
        }

        RecommendModel oldest = recentRecommends.get(0);
        try {
            JSONObject json = new JSONObject(oldest.getPayloadJson());

            RecipeDto recipeDto = RecipeDto.builder()
                    .name(json.optString("name", "요리"))
                    .shortDesc(json.optString("shortDesc", ""))
                    .cookTimeMin(json.optInt("cookTimeMin", 20))
                    .youtubeUrl(json.optString("youtubeUrl", ""))
                    .thumbnailUrl(json.optString("thumbnailUrl", ""))
                    .build();

            RecommendResponseDto dto = RecommendResponseDto.fromRecipe(
                    CharacterType.earth,
                    recipeDto);
            dto.setRecommendationComment(json.optString("recommendationComment", "맛있게 드세요!"));
            return dto;
        } catch (Exception e) {
            return null;
        }
    }
}
