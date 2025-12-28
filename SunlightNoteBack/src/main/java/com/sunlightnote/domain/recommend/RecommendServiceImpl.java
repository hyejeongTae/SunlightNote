package com.sunlightnote.domain.recommend;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sunlightnote.domain.dailylog.DailyLogDao;
import com.sunlightnote.domain.dailylog.DailyLogModel;
import com.sunlightnote.domain.recommend.book.BookRecommendServiceImpl;
import com.sunlightnote.domain.recommend.cafe.CafeRecommendServiceImpl;
import com.sunlightnote.domain.recommend.recipe.RecipeRecommendServiceImpl;
import com.sunlightnote.domain.recommend.trail.TrailRecommendServiceImpl;
import com.sunlightnote.domain.recommend.type.CharacterType;
import com.sunlightnote.domain.usercharacter.UserCharacterDao;
import com.sunlightnote.domain.usercharacter.UserCharacterResponseDto;

@Service
public class RecommendServiceImpl implements RecommendService {

    private static final Logger logger = LoggerFactory.getLogger(RecommendServiceImpl.class);

    private final UserCharacterDao userCharacterDao;

    private final DailyLogDao dailyLogDao;
    private final RecommendDao recommendDao;
    private final BookRecommendServiceImpl bookRecommendService;
    private final CafeRecommendServiceImpl cafeRecommendService;
    private final TrailRecommendServiceImpl trailRecommendService;
    private final RecipeRecommendServiceImpl recipeRecommendService;
    private final ObjectMapper objectMapper;

    public RecommendServiceImpl(UserCharacterDao userCharacterDao,
            DailyLogDao dailyLogDao,
            BookRecommendServiceImpl bookRecommendService,
            CafeRecommendServiceImpl cafeRecommendService,
            TrailRecommendServiceImpl trailRecommendService,
            RecipeRecommendServiceImpl recipeRecommendService,
            RecommendDao recommendDao,
            ObjectMapper objectMapper) {
        this.userCharacterDao = userCharacterDao;
        this.dailyLogDao = dailyLogDao;
        this.bookRecommendService = bookRecommendService;
        this.cafeRecommendService = cafeRecommendService;
        this.trailRecommendService = trailRecommendService;
        this.recipeRecommendService = recipeRecommendService;
        this.recommendDao = recommendDao;
        this.objectMapper = objectMapper;
    }

    // 오늘의 취미 추천 생성
    @Override
    public RecommendResponseDto getTodayRecommendation(Long userId, Double lat, Double lng) {
        LocalDate today = LocalDate.now();

        // 1. 오늘의 데일리 로그 조회해서 기록이 없으면 추천 생성하지 않음
        DailyLogModel dailyLog = dailyLogDao.findByUserIdAndDate(userId, today);
        if (dailyLog == null) {
            return null;
        }

        Long dailyLogId = dailyLog.getId();

        // 2. 이미 저장된 추천 있으면 그대로 반환
        RecommendModel saved = recommendDao.selectByUserIdAndDate(userId, today);
        if (saved != null) {
            return toDto(saved);
        }

        // 3. 없으면 새로 생성
        RecommendResponseDto dto = createRecommendation(userId, today, dailyLogId, lat, lng);

        // 4. DB 저장
        saveRecommendation(userId, dailyLogId, today, dto);

        return dto;
    }

    // 오늘의 4가지 타입 추천 모두 생성
    @Override
    public List<RecommendResponseDto> getAllTodayRecommendations(Long userId, Double lat, Double lng) {
        LocalDate today = LocalDate.now();

        // 1. 오늘의 데일리 로그 조회해서 기록이 없으면 추천 생성하지 않음
        DailyLogModel dailyLog = dailyLogDao.findByUserIdAndDate(userId, today);
        if (dailyLog == null) {
            return java.util.Collections.emptyList();
        }

        Long dailyLogId = dailyLog.getId();

        // 2. 이미 저장된 추천들이 있는지 확인

        // 보유 타입 (id와 type 정보를 포함한 DTO 리스트 조회)
        List<UserCharacterResponseDto> myCharacters = userCharacterDao.selectAllUserCharacters(userId);
        List<String> myCharacterTypes = new ArrayList<>();
        if (myCharacters != null) {
            myCharacterTypes = myCharacters.stream()
                    .map(UserCharacterResponseDto::getCharacterType)
                    .collect(Collectors.toList());
        }

        System.out.println("보유 캐릭터 타입 리스트: " + myCharacterTypes);

        List<RecommendModel> saved = recommendDao.selectAllByUserIdAndDate(userId, today);
        if (saved == null) {
            saved = new ArrayList<>();
        }

        Set<CharacterType> savedTypes = saved.stream().map(RecommendModel::getCharacterType)
                .collect(Collectors.toSet());

        System.out.println("현재 저장된 추천 타입들: " + savedTypes);

        // 3. 4가지 타입 추천 모두 생성 (보유한 캐릭터 타입에 대해서만)
        // wind
        if (myCharacterTypes.contains(CharacterType.wind.getValue())
                && !savedTypes.contains(CharacterType.wind)) {
            RecommendResponseDto dto = bookRecommendService.recommendBookFromDailyLog(userId);
            saveRecommendation(userId, dailyLogId, today, dto);
        }

        // water
        if (myCharacterTypes.contains(CharacterType.water.getValue())
                && !savedTypes.contains(CharacterType.water)) {
            RecommendResponseDto dto = cafeRecommendService.recommend(userId, lat, lng);
            saveRecommendation(userId, dailyLogId, today, dto);
        }

        // grass
        if (myCharacterTypes.contains(CharacterType.grass.getValue())
                && !savedTypes.contains(CharacterType.grass)) {
            RecommendResponseDto dto = trailRecommendService.recommend(userId, lat, lng);
            saveRecommendation(userId, dailyLogId, today, dto);
        }

        // earth
        if (myCharacterTypes.contains(CharacterType.earth.getValue())
                && !savedTypes.contains(CharacterType.earth)) {
            System.out.println("흙 타입(레시피) 추천 생성 시작");
            RecommendResponseDto dto = recipeRecommendService.recommend(userId);
            saveRecommendation(userId, dailyLogId, today, dto);
            System.out.println("흙 타입(레시피) 추천 저장 완료");
        }

        // 최종 DB 기준 반환 (저장된 것만)
        List<RecommendModel> finalSaved = recommendDao.selectAllByUserIdAndDate(userId, today);
        return finalSaved.stream()
                .map(this::toDto)
                .collect(java.util.stream.Collectors.toList());
    }

    // 해당 날짜의 취미 추천 조회 (여러 타입)
    @Override
    public List<RecommendResponseDto> getRecommendationsByDailyLogId(Long userId, Long dailyLogId) {
        // 해당 daily_log_id에 저장된 추천이 있으면 반환, 없으면 null 반환
        DailyLogModel dailyLog = dailyLogDao.findById(dailyLogId);
        if (dailyLog == null)
            return Collections.emptyList();

        if (!dailyLog.getUserId().equals(userId))
            throw new IllegalArgumentException("FORBIDDEN");

        List<RecommendModel> saved = recommendDao.selectAllByDailyLogId(dailyLogId);
        if (saved == null || saved.isEmpty()) {
            return Collections.emptyList();
        }

        return saved.stream()
                .map(this::toDto)
                .collect(java.util.stream.Collectors.toList());
    }

    // 특정 daily_log_id에 저장된 추천 삭제
    @Override
    public void deleteRecommendByDailyLogId(Long dailyLogId) {
        recommendDao.deleteByDailyLogId(dailyLogId);
    }

    // 특정 날짜 추천 조회 (여러 타입) (생성 금지: 저장된 것만 반환)
    @Override
    public List<RecommendResponseDto> getRecommendationsByDate(Long userId, LocalDate date) {
        List<RecommendModel> saved = recommendDao.selectAllByUserIdAndDate(userId, date);
        if (saved == null || saved.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        return saved.stream()
                .map(this::toDto)
                .collect(java.util.stream.Collectors.toList());
    }

    // 캐릭터 타입에 따라 분기해서 각 타입별 Service 호출
    @Override
    public RecommendResponseDto createRecommendation(Long userId, LocalDate date, Long dailyLogId,
            Double lat,
            Double lng) {

        CharacterType type = findMainCharacterType(userId);

        return switch (type) {
            case wind -> bookRecommendService.recommendBookFromDailyLog(userId); // 책
            case water -> cafeRecommendService.recommend(userId, lat, lng); // 카페
            case grass -> trailRecommendService.recommend(userId, lat, lng); // 산책로
            case earth -> recipeRecommendService.recommend(userId); // 레시피
        };
    }

    // 오늘의 취미 추천 저장
    @Override
    public void saveRecommendation(Long userId, Long dailyLogId, LocalDate date, RecommendResponseDto dto) {
        if (dto == null) {
            return;
        }

        try {
            RecommendModel model = new RecommendModel();
            model.setUserId(userId);
            model.setDailyLogId(dailyLogId);
            model.setDate(date);
            model.setCharacterType(dto.getCharacterType());
            model.setCategory(dto.getCategory());
            model.setPayloadJson(objectMapper.writeValueAsString(dto));

            recommendDao.insert(model);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("추천 결과 JSON 직렬화 실패", e);
        } catch (org.springframework.dao.DuplicateKeyException e) {
            // 동시 요청 등으로 이미 저장된 경우 무시 (정상 상황)
            logger.warn("Recommendation already exists for userId: {}, date: {}, type: {}",
                    userId, date, dto.getCharacterType());
        }
    }

    // 추천 모델을 dto로 변환
    @Override
    public RecommendResponseDto toDto(RecommendModel model) {
        try {
            return objectMapper.readValue(model.getPayloadJson(), RecommendResponseDto.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("추천 결과 JSON 역직렬화 실패", e);
        }
    }

    // 사용자의 메인 캐릭터 타입 조회
    @Override
    public CharacterType findMainCharacterType(Long userId) {
        UserCharacterResponseDto mainChar = userCharacterDao.selectMainCharacter(userId);
        if (mainChar == null) {
            return CharacterType.grass; // 기본값
        }
        System.out.println("캐릭터 타입 : " + mainChar.getCharacterType());
        return CharacterType.fromValue(mainChar.getCharacterType());
    }

}
