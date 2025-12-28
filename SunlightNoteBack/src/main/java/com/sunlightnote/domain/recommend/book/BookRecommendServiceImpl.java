package com.sunlightnote.domain.recommend.book;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.json.JSONObject;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sunlightnote.domain.dailylog.DailyLogDao;
import com.sunlightnote.domain.dailylog.DailyLogModel;
import com.sunlightnote.domain.recommend.RecommendDao;
import com.sunlightnote.domain.recommend.RecommendModel;
import com.sunlightnote.domain.recommend.RecommendResponseDto;
import com.sunlightnote.domain.recommend.type.CharacterType;
import com.sunlightnote.domain.recommend.type.RecommendCategory;
import com.sunlightnote.external.book.KakaoBookClient;
import com.sunlightnote.external.book.KakaoBookResponse;
import com.sunlightnote.external.book.KakaoBookDocument;

@Service
public class BookRecommendServiceImpl implements BookRecommendService {

    private final DailyLogDao dailyLogDao;
    private final AiBookKeywordService aiBookKeywordService;
    private final KakaoBookClient kakaoBookClient;
    private final RecommendDao recommendDao;

    public BookRecommendServiceImpl(DailyLogDao dailyLogDao,
            AiBookKeywordService aiBookKeywordService,
            KakaoBookClient kakaoBookClient,
            RecommendDao recommendDao) {
        this.dailyLogDao = dailyLogDao;
        this.aiBookKeywordService = aiBookKeywordService;
        this.kakaoBookClient = kakaoBookClient;
        this.recommendDao = recommendDao;
    }

    @Override
    @Transactional(readOnly = true)
    public RecommendResponseDto recommendBookFromDailyLog(Long userId) {
        System.out.println("========== BookRecommendServiceImpl START ==========");
        System.out.println("Received userId: " + userId);

        LocalDate date = LocalDate.now();
        DailyLogModel dailyLog = dailyLogDao.findByUserIdAndDate(userId, date);

        while (dailyLog == null) {
            date = date.minusDays(1);
            dailyLog = dailyLogDao.findByUserIdAndDate(userId, date);
            System.out.println(date + " : " + dailyLog);
            if (date.isBefore(LocalDate.now().minusDays(7))) {
                break;
            }

        }

        String emotion = "normal";
        String comment = "";
        String dailySummary = "";
        String query = "";

        if (dailyLog != null) {
            System.out.println(">>> Found DailyLog for date: " + date);
            System.out.println("Emotion: " + dailyLog.getEmotion());
            System.out.println("Comment: " + dailyLog.getComment());
            System.out.println("Summary: " + dailyLog.getDailySummary());

            emotion = dailyLog.getEmotion();
            comment = dailyLog.getComment();
            dailySummary = dailyLog.getDailySummary();

            AiBookKeywordResponseDto keywordResponse = aiBookKeywordService.generateBookKeyword(emotion, comment,
                    dailySummary);
            System.out.println("AI Generated Keyword: " + keywordResponse.getQuery());
            query = keywordResponse.getQuery();
        } else {
            System.out.println(">>> No DailyLog found. Using default fallback settings.");
        }
        if (query == null || query.isBlank()) {
            query = buildFallbackQuery(emotion, comment);
            System.out.println("Query is blank, using fallback: " + query);
        }
        System.out.println("Final Query Request to Kakao: " + query);

        KakaoBookResponse kakaoResponse = kakaoBookClient.searchBooks(query, 5);
        if (kakaoResponse != null && kakaoResponse.getDocuments() != null && !kakaoResponse.getDocuments().isEmpty()) {
            System.out.println("Kakao API Response Count: " + kakaoResponse.getDocuments().size());
        } else {
            System.out.println("Kakao API Response is NULL or Empty. Retrying with fallback query...");
            String fallbackQuery = buildFallbackQuery(emotion, comment);
            System.out.println("Fallback Query: " + fallbackQuery);
            kakaoResponse = kakaoBookClient.searchBooks(fallbackQuery, 5);

            if (kakaoResponse != null && kakaoResponse.getDocuments() != null) {
                System.out.println("Fallback Search Result Count: " + kakaoResponse.getDocuments().size());
            }
        }

        // 최근 15일간 추천한 책 제외
        Set<String> recentBookTitles = getRecentRecommendedBookTitles(userId);
        KakaoBookDocument firstBook = null;

        if (kakaoResponse != null && kakaoResponse.getDocuments() != null && !kakaoResponse.getDocuments().isEmpty()) {
            List<KakaoBookDocument> filteredBooks = new ArrayList<>();

            for (KakaoBookDocument book : kakaoResponse.getDocuments()) {
                if (!recentBookTitles.contains(book.getTitle())) {
                    filteredBooks.add(book);
                } else {
                    System.out.println("[BookRecommend] 최근 추천 제외: " + book.getTitle());
                }
            }

            // 모두 제외된 경우: 가장 오래된 추천 재사용
            if (filteredBooks.isEmpty()) {
                System.out.println("[BookRecommend] 모든 후보가 최근 추천됨 → 가장 오래된 추천 재사용");
                return getOldestRecommendedBook(userId);
            }

            firstBook = filteredBooks.get(0);
        }

        // RecommendResponseDto 생성
        RecommendResponseDto dto = new RecommendResponseDto();
        dto.setCategory(RecommendCategory.BOOK);
        dto.setCharacterType(CharacterType.wind);

        if (firstBook != null) {
            dto.setTitle(firstBook.getTitle());

            String author = "";
            if (firstBook.getAuthors() != null && !firstBook.getAuthors().isEmpty()) {
                author = String.join(", ", firstBook.getAuthors());
            }
            dto.setAuthor(author);

            dto.setThumbnailUrl(firstBook.getThumbnail());

            // AI 요약 -> 추천 사유(Comment)로 설정
            try {
                String aiSummary = aiBookKeywordService.generateBookSummary(firstBook.getTitle(),
                        firstBook.getContents(), emotion);
                System.out.println("AI Book Summary Generated: " + aiSummary);

                dto.setRecommendationComment(aiSummary); // AI 멘트는 말풍선용 코멘트로
                dto.setSummary(firstBook.getContents()); // 책 줄거리는 원본 그대로
            } catch (Exception e) {
                System.out.println("AI Summary Generation Failed, using default comment: " + e.getMessage());
                dto.setRecommendationComment("이 책이 마음에 드실 거예요.");
                dto.setSummary(firstBook.getContents());
            }
            dto.setDetailUrl(firstBook.getUrl());
        }

        System.out.println("Recommendation Created: " + dto.getTitle());
        System.out.println("========== BookRecommendServiceImpl END ==========");
        return dto;
    }

    private String buildFallbackQuery(String emotion, String comment) {
        String base = "이야기";

        if (emotion != null) {
            switch (emotion.toLowerCase()) {
                case "tired":
                    base = "회복";
                    break;

                case "happy":
                    base = "설렘";
                    break;

                case "normal":
                    base = "일상 마음";
                    break;

                default:
                    base = "이야기";
            }
        }

        return base;
    }

    /**
     * 최근 15일간 추천한 책 제목 조회
     */
    private Set<String> getRecentRecommendedBookTitles(Long userId) {
        LocalDate endDate = LocalDate.now().minusDays(1); // 오늘 제외
        LocalDate startDate = endDate.minusDays(14); // 15일간

        List<RecommendModel> recentRecommends = recommendDao.selectRecentByUserIdAndType(
                userId, CharacterType.wind.getValue(), startDate, endDate);

        Set<String> bookTitles = new HashSet<>();
        for (RecommendModel model : recentRecommends) {
            try {
                JSONObject json = new JSONObject(model.getPayloadJson());
                String title = json.optString("title");
                if (title != null && !title.isEmpty()) {
                    bookTitles.add(title);
                }
            } catch (Exception e) {
                // JSON 파싱 실패 시 무시
            }
        }
        return bookTitles;
    }

    /**
     * 가장 오래된 추천을 재사용 (fallback)
     */
    private RecommendResponseDto getOldestRecommendedBook(Long userId) {
        LocalDate endDate = LocalDate.now().minusDays(1);
        LocalDate startDate = endDate.minusDays(14);

        List<RecommendModel> recentRecommends = recommendDao.selectRecentByUserIdAndType(
                userId, CharacterType.wind.getValue(), startDate, endDate);

        if (recentRecommends.isEmpty()) {
            // 빈 dto 반환 (fallback의 fallback)
            RecommendResponseDto dto = new RecommendResponseDto();
            dto.setCategory(RecommendCategory.BOOK);
            dto.setCharacterType(CharacterType.wind);
            dto.setTitle("추천할 책이 없습니다");
            dto.setRecommendationComment("조금 더 일지를 작성해주세요!");
            return dto;
        }

        // 가장 오래된 것 (ORDER BY date ASC로 첫 번째)
        RecommendModel oldest = recentRecommends.get(0);
        try {
            JSONObject json = new JSONObject(oldest.getPayloadJson());

            RecommendResponseDto dto = new RecommendResponseDto();
            dto.setCategory(RecommendCategory.BOOK);
            dto.setCharacterType(CharacterType.wind);
            dto.setTitle(json.optString("title", "책"));
            dto.setAuthor(json.optString("author", ""));
            dto.setThumbnailUrl(json.optString("thumbnailUrl", ""));
            dto.setRecommendationComment(json.optString("recommendationComment", "이 책 어때?"));
            return dto;
        } catch (Exception e) {
            RecommendResponseDto dto = new RecommendResponseDto();
            dto.setCategory(RecommendCategory.BOOK);
            dto.setCharacterType(CharacterType.wind);
            dto.setTitle("추천할 책이 없습니다");
            dto.setRecommendationComment("조금 더 일지를 작성해주세요!");
            return dto;
        }
    }
}