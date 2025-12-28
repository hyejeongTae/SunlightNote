package com.sunlightnote.domain.dailymeal;

import java.time.LocalDate;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.sunlightnote.domain.dailymeal.meal.DailyMealDto;

public interface DailyMealService {

	/**
	 * 식사 생성 (음식 포함)
	 */
	DailyMealDto createDailyMeal(DailyMealRequestDto request);

	/**
	 * 식사 조회 (음식 포함)
	 */
	DailyMealDto getDailyMeal(Long dailyMealId);

	/**
	 * DailyLog의 모든 식사 조회
	 */
	List<DailyMealDto> getDailyMealsByDailyLogId(Long dailyLogId);

	/**
	 * 식사 수정 (메타데이터만)
	 */
	DailyMealDto updateDailyMeal(Long dailyMealId, DailyMealRequestDto request);

	/**
	 * 식사 삭제 (음식 및 이미지 함께 삭제)
	 */
	void deleteDailyMeal(Long dailyMealId);

	/**
	 * 날짜 범위로 식사 조회
	 */
	List<DailyMealDto> getDailyMealsByDateRange(Long userId, LocalDate startDate, LocalDate endDate);

	/**
	 * 음식 추가
	 */
	DailyMealDto addFood(Long dailyMealId, DailyMealRequestDto.FoodItemDto food);

	/**
	 * 음식 수정
	 */
	DailyMealDto updateFood(Long foodId, DailyMealRequestDto.FoodItemDto food);

	/**
	 * 음식 삭제
	 */
	void deleteFood(Long foodId);

	/**
	 * 이미지 업로드
	 */
	String uploadImage(Long dailyMealId, MultipartFile file);

	/**
	 * 이미지 삭제
	 */
	void deleteImage(Long dailyMealId);

	/**
	 * DailyLog ID로 모든 식사 삭제 (Cascade Delete용)
	 */
	void deleteDailyMealsByDailyLogId(Long dailyLogId);
}
