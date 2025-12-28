package com.sunlightnote.domain.dailylog;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sunlightnote.domain.dailymeal.DailyMealService;
import com.sunlightnote.domain.dailymeal.meal.DailyMealDto;
import com.sunlightnote.domain.walklog.WalkLogDao;
import com.sunlightnote.domain.weather.WeatherDto;
import com.sunlightnote.domain.weather.WeatherService;
import com.sunlightnote.external.ai.AiService;
import com.sunlightnote.domain.usercharacter.UserCharacterDao;
import com.sunlightnote.domain.usercharacter.UserCharacterResponseDto;
import com.sunlightnote.domain.egg.EggService;
import com.sunlightnote.domain.recommend.RecommendDao;
import com.sunlightnote.domain.egg.EggDto;

@Service
public class DailyLogServiceImpl implements DailyLogService {

	private final DailyLogDao dailyLogDao;
	private final WalkLogDao walkLogDao;
	private final WeatherService weatherService;
	private final DailyMealService dailyMealService;
	private final AiService aiService;
	private final UserCharacterDao userCharacterDao;
	private final EggService eggService;
	private final RecommendDao recommendDao;

	@Autowired
	public DailyLogServiceImpl(DailyLogDao dailyLogDao, WalkLogDao walkLogDao, WeatherService weatherService,
			DailyMealService dailyMealService, AiService aiService, UserCharacterDao userCharacterDao,
			EggService eggService, RecommendDao recommendDao) {
		this.dailyLogDao = dailyLogDao;
		this.walkLogDao = walkLogDao;
		this.weatherService = weatherService;
		this.dailyMealService = dailyMealService;
		this.aiService = aiService;
		this.userCharacterDao = userCharacterDao;
		this.eggService = eggService;
		this.recommendDao = recommendDao;
	}

	// 특정 날짜 일지의 조회
	@Override
	public DailyLogResponseDto getDailyLog(Long userId, LocalDate date) {
		DailyLogModel model = dailyLogDao.findByUserIdAndDate(userId, date);
		DailyLogResponseDto dto = DailyLogResponseDto.fromModel(model);

		// DailyMeal 목록 조회 및 설정
		if (model != null && model.getId() != null) {
			List<DailyMealDto> meals = dailyMealService.getDailyMealsByDailyLogId(model.getId());
			dto.setMeals(meals);
		}

		return dto;
	}

	// 새로운 일지 생성
	// 날씨 정보 포함된 경우 날씨 데이터 함께 저장
	@Override
	public DailyLogResponseDto createDailyLog(Long userId, DailyLogRequestDto request) {
		DailyLogModel model = new DailyLogModel();

		model.setUserId(userId);
		model.setDate(request.getDate());
		model.setEmotion(request.getEmotion());
		model.setSleepMinutes(request.getSleepMinutes() != null ? request.getSleepMinutes() : 0);
		model.setWaterIntakeCup(request.getWaterIntakeCup() != null ? request.getWaterIntakeCup() : 0);
		model.setTotalWalkMinutes(request.getTotalWalkMinutes() != null ? request.getTotalWalkMinutes() : 0);
		model.setComment(request.getComment());

		if (request.getLat() != null && request.getLon() != null) {
			WeatherDto weather = weatherService.getCurrentWeather(request.getLat(), request.getLon());
			if (weather != null) {
				model.setWeatherMain(weather.getMain());
				model.setWeatherIcon(weather.getIcon());
				model.setWeatherTemp(weather.getTemp());
			}
		}

		// AI 서비스를 사용하여 commentShort와 dailySummary 자동 생성
		boolean isHatched = false;
		// 첫 데일리 로그 작성 시 알 부화 체크 (로그 개수가 0개이고, 알이 있으며 아직 부화 안 된 상태)
		if (dailyLogDao.countByUserId(userId) == 0) {
			EggDto myEgg = eggService.checkMyEgg(userId);
			if (myEgg != null && myEgg.getHatchedYn() == 'N') {
				int hatchResult = eggService.directlyHatch(userId);
				if (hatchResult == 1) {
					isHatched = true;
				}
			}
		}

		String characterType = getUserCharacterType(userId);
		String generatedCommentShort = aiService.generateCommentShort(model, characterType);
		model.setCommentShort(generatedCommentShort);

		String generatedDailySummary = aiService.generateDailySummary(model, characterType);
		model.setDailySummary(generatedDailySummary);

		dailyLogDao.insert(model);

		DailyLogResponseDto dto = DailyLogResponseDto.fromModel(model);
		dto.setIsHatched(isHatched);
		return dto;
	}

	// 일지 업데이트
	@Override
	public DailyLogResponseDto updateDailyLog(Long userId, Long dailyLogId, DailyLogRequestDto request) {
		DailyLogModel existing = dailyLogDao.findById(dailyLogId);
		if (existing == null) {
			throw new IllegalArgumentException("DAILY_LOG_NOT_FOUND");
		}

		if (!existing.getUserId().equals(userId)) {
			throw new IllegalArgumentException("FORBIDDEN");
		}

		// 각 항목이 null이 아닐 때만 업데이트
		if (request.getEmotion() != null) {
			existing.setEmotion(request.getEmotion());
		}
		if (request.getSleepMinutes() != null) {
			existing.setSleepMinutes(request.getSleepMinutes());
		}
		if (request.getWaterIntakeCup() != null) {
			existing.setWaterIntakeCup(request.getWaterIntakeCup());
		}
		if (request.getTotalWalkMinutes() != null) {
			// 사용자가 마음대로 수정 가능
			existing.setTotalWalkMinutes(request.getTotalWalkMinutes());
		}
		if (request.getComment() != null) {
			existing.setComment(request.getComment());
		}

		// 날씨 정보 업데이트
		if (request.getLat() != null && request.getLon() != null) {
			WeatherDto weather = weatherService.getCurrentWeather(request.getLat(), request.getLon());
			if (weather != null) {
				existing.setWeatherMain(weather.getMain());
				existing.setWeatherIcon(weather.getIcon());
				existing.setWeatherTemp(weather.getTemp());
			}
		}

		// AI 서비스를 사용하여 commentShort와 dailySummary 재생성
		String characterType = getUserCharacterType(userId);
		String generatedCommentShort = aiService.generateCommentShort(existing, characterType);
		existing.setCommentShort(generatedCommentShort);

		String generatedDailySummary = aiService.generateDailySummary(existing, characterType);
		existing.setDailySummary(generatedDailySummary);

		dailyLogDao.update(existing);

		return DailyLogResponseDto.fromModel(existing);

	}

	// 일지 삭제
	@Override
	public void deleteDailyLog(Long userId, Long dailyLogId) {
		DailyLogModel existing = dailyLogDao.findById(dailyLogId);
		if (existing == null)
			throw new IllegalArgumentException("DAILY_LOG_NOT_FOUND");

		if (!existing.getUserId().equals(userId))
			throw new IllegalArgumentException("FORBIDDEN");

		// 연관된 WalkLog도 삭제
		walkLogDao.deleteByDailyLogId(dailyLogId);
		// 연관된 DailyMeal도 삭제 (이미지, 음식 포함)
		dailyMealService.deleteDailyMealsByDailyLogId(dailyLogId);
		// 연관된 recommend도 삭제
		recommendDao.deleteByDailyLogId(dailyLogId);

		dailyLogDao.delete(dailyLogId);
	}

	// 날짜 범위로 DailyLog 조회 (WeeklySummary/MonthlySummary용)
	@Override
	public List<DailyLogResponseDto> getDailyLogsByDateRange(Long userId, LocalDate startDate, LocalDate endDate) {
		List<DailyLogModel> models = dailyLogDao.findByUserIdAndDateRange(userId, startDate, endDate);
		List<DailyLogResponseDto> dtoList = new ArrayList<>();

		for (int i = 0; i < models.size(); i++) {
			DailyLogModel model = models.get(i);
			DailyLogResponseDto dto = DailyLogResponseDto.fromModel(model);

			// DailyMeal 목록 조회 및 설정
			if (model.getId() != null) {
				List<DailyMealDto> meals = dailyMealService.getDailyMealsByDailyLogId(model.getId());
				dto.setMeals(meals);
			}

			dtoList.add(dto);
		}
		return dtoList;
	}

	// 분석되지 않은 일지 7개 조회 (WeeklySummary용)
	@Override
	public List<DailyLogResponseDto> getUnanalyzedDailyLogs(Long userId) {

		List<DailyLogModel> models = dailyLogDao.findTop7ByUserIdAndDailyAnalysisFalse(userId);
		List<DailyLogResponseDto> dtoList = new ArrayList<>();

		for (int i = 0; i < models.size(); i++) {
			DailyLogModel model = models.get(i);
			DailyLogResponseDto dto = DailyLogResponseDto.fromModel(model);

			// DailyMeal 목록 조회 및 설정
			if (model.getId() != null) {
				List<DailyMealDto> meals = dailyMealService.getDailyMealsByDailyLogId(model.getId());
				dto.setMeals(meals);
			}

			dtoList.add(dto);
		}
		return dtoList;
	}

	// 일지들의 분석 상태를 true로 변경
	@Override
	public void markDailyLogsAsTrue(List<Long> dailyLogIds) {
		if (dailyLogIds != null && !dailyLogIds.isEmpty()) {
			dailyLogDao.updateDailyAnalysisStatus(dailyLogIds, true);
		}
	}

	/**
	 * 사용자의 메인 캐릭터 타입 조회
	 * 캐릭터가 없거나 조회 실패 시 기본값 "wind" 반환
	 */
	private String getUserCharacterType(Long userId) {
		try {
			UserCharacterResponseDto mainCharacter = userCharacterDao.selectMainCharacter(userId);
			if (mainCharacter != null && mainCharacter.getCharacterType() != null) {
				return mainCharacter.getCharacterType().toLowerCase();
			}
		} catch (Exception e) {
			// 조회 실패 시 기본값 사용
		}
		return "wind"; // 기본값
	}

}
