package com.sunlightnote.domain.dailymeal;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.sunlightnote.domain.dailymeal.food.DailyMealFoodDao;
import com.sunlightnote.domain.dailymeal.food.DailyMealFoodDto;
import com.sunlightnote.domain.dailymeal.food.DailyMealFoodModel;
import com.sunlightnote.domain.dailymeal.meal.DailyMealDao;
import com.sunlightnote.domain.dailymeal.meal.DailyMealDto;
import com.sunlightnote.domain.dailymeal.meal.DailyMealModel;
import com.sunlightnote.domain.meal.MealDao;
import com.sunlightnote.domain.meal.MealDto;
import com.sunlightnote.global.util.FileUploadUtil;

@Service
public class DailyMealServiceImpl implements DailyMealService {

    private final DailyMealDao dailyMealDao;
    private final DailyMealFoodDao dailyMealFoodDao;
    private final MealDao mealDao;
    private final FileUploadUtil fileUploadUtil;

    @Autowired
    public DailyMealServiceImpl(DailyMealDao dailyMealDao, DailyMealFoodDao dailyMealFoodDao,
            MealDao mealDao, FileUploadUtil fileUploadUtil) {
        this.dailyMealDao = dailyMealDao;
        this.dailyMealFoodDao = dailyMealFoodDao;
        this.mealDao = mealDao;
        this.fileUploadUtil = fileUploadUtil;
    }

    /**
     * 
     * 식사 생성 (음식 포함)
     */
    @Override
    @Transactional
    public DailyMealDto createDailyMeal(DailyMealRequestDto request) {
        if (request == null) {
            throw new IllegalArgumentException("요청 데이터가 없습니다.");
        }

        // 1. 식사 메타데이터 생성
        DailyMealModel meal = new DailyMealModel();
        meal.setDailyLogId(request.getDailyLogId());
        meal.setDate(request.getDate());
        meal.setMealType(request.getMealType());
        dailyMealDao.insert(meal);

        // 2. 음식 목록 생성
        if (request.getFoods() != null && !request.getFoods().isEmpty()) {
            for (DailyMealRequestDto.FoodItemDto foodDto : request.getFoods()) {
                DailyMealFoodModel food = new DailyMealFoodModel();
                food.setDailyMealId(meal.getId());

                // mealName이 있으면 이름으로 조회하여 mealId 설정
                MealDto mealDto = null;
                if (foodDto.getMealName() != null && !foodDto.getMealName().trim().isEmpty()) {
                    mealDto = setMealByName(food, foodDto.getMealName());
                } else {
                    food.setMealId(foodDto.getMealId());
                }

                food.setCustomMeal(foodDto.getCustomMeal());

                // customMeal인 경우 사용자가 입력한 영양정보 설정
                if (foodDto.getCustomMeal() != null && food.getMealId() == null) {
                    food.setCarbs(foodDto.getCarbs());
                    food.setPro(foodDto.getPro());
                    food.setFat(foodDto.getFat());
                }

                // 영양성분 설정 (mealDto가 있으면 재사용, 없으면 DB 조회)
                applyMealNutrition(food, mealDto);

                dailyMealFoodDao.insert(food);
            }
        }

        // 3. 생성된 식사 조회 (음식 포함)
        return getDailyMeal(meal.getId());
    }

    /**
     * 식사 조회 (음식 포함)
     */
    @Override
    public DailyMealDto getDailyMeal(Long dailyMealId) {
        if (dailyMealId == null) {
            throw new IllegalArgumentException("dailyMealId는 필수입니다.");
        }

        // 식사 메타데이터 조회
        DailyMealModel meal = dailyMealDao.selectById(dailyMealId);
        if (meal == null) {
            throw new IllegalArgumentException("해당 ID의 식사를 찾을 수 없습니다. ID: " + dailyMealId);
        }

        // 음식 목록 조회
        List<DailyMealFoodModel> foods = dailyMealFoodDao.selectByDailyMealId(dailyMealId);

        // DTO 변환
        DailyMealDto dto = DailyMealDto.fromModel(meal);
        dto.setFoods(foods.stream()
                .map(DailyMealFoodDto::fromModel)
                .collect(Collectors.toList()));

        return dto;
    }

    /**
     * DailyLog의 모든 식사 조회
     */
    @Override
    public List<DailyMealDto> getDailyMealsByDailyLogId(Long dailyLogId) {
        if (dailyLogId == null) {
            throw new IllegalArgumentException("dailyLogId는 필수입니다.");
        }

        List<DailyMealModel> meals = dailyMealDao.selectByDailyLogId(dailyLogId);
        List<DailyMealDto> dtoList = new ArrayList<>();

        for (DailyMealModel meal : meals) {
            DailyMealDto dto = getDailyMeal(meal.getId());
            dtoList.add(dto);
        }

        return dtoList;
    }

    /**
     * 식사 수정
     */
    @Override
    @Transactional
    public DailyMealDto updateDailyMeal(Long dailyMealId, DailyMealRequestDto request) {
        if (dailyMealId == null) {
            throw new IllegalArgumentException("dailyMealId는 필수입니다.");
        }

        DailyMealModel existing = dailyMealDao.selectById(dailyMealId);
        if (existing == null) {
            throw new IllegalArgumentException("해당 식사를 찾을 수 없습니다.");
        }

        if (request.getDate() != null) {
            existing.setDate(request.getDate());
        }
        if (request.getMealType() != null) {
            existing.setMealType(request.getMealType());
        }
        dailyMealDao.update(existing);

        // 음식 목록 재생성 (기존 삭제 후 새로 생성)
        if (request.getFoods() != null) {
            dailyMealFoodDao.deleteByDailyMealId(dailyMealId);

            for (DailyMealRequestDto.FoodItemDto foodDto : request.getFoods()) {
                DailyMealFoodModel food = new DailyMealFoodModel();
                food.setDailyMealId(dailyMealId);

                // mealName이 있으면 이름으로 조회하여 mealId 설정
                MealDto mealDto = null;
                if (foodDto.getMealName() != null && !foodDto.getMealName().trim().isEmpty()) {
                    mealDto = setMealByName(food, foodDto.getMealName());
                } else {
                    food.setMealId(foodDto.getMealId());
                }

                food.setCustomMeal(foodDto.getCustomMeal());

                // customMeal인 경우 사용자가 입력한 영양정보 설정
                if (foodDto.getCustomMeal() != null && food.getMealId() == null) {
                    food.setCarbs(foodDto.getCarbs());
                    food.setPro(foodDto.getPro());
                    food.setFat(foodDto.getFat());
                }

                // 영양성분 설정
                applyMealNutrition(food, mealDto);

                dailyMealFoodDao.insert(food);
            }
        }

        return getDailyMeal(dailyMealId);
    }

    /**
     * 식사 삭제 (음식 및 이미지도 함께 삭제)
     */
    @Override
    @Transactional
    public void deleteDailyMeal(Long dailyMealId) {
        if (dailyMealId == null) {
            throw new IllegalArgumentException("dailyMealId는 필수입니다.");
        }

        DailyMealModel meal = dailyMealDao.selectById(dailyMealId);
        if (meal != null) {
            // 이미지 파일 삭제
            if (meal.getImagePath() != null) {
                fileUploadUtil.deleteFile(meal.getImagePath());
            }

            // 음식 삭제
            dailyMealFoodDao.deleteByDailyMealId(dailyMealId);

            // 식사 삭제
            dailyMealDao.delete(dailyMealId);
        }
    }

    /**
     * 날짜 범위로 식사 조회
     */
    @Override
    public List<DailyMealDto> getDailyMealsByDateRange(Long userId, LocalDate startDate, LocalDate endDate) {
        if (userId == null || startDate == null || endDate == null) {
            throw new IllegalArgumentException("모든 파라미터는 필수입니다.");
        }

        List<DailyMealModel> meals = dailyMealDao.findByUserIdAndDateRange(userId, startDate, endDate);
        List<DailyMealDto> dtoList = new ArrayList<>();

        for (DailyMealModel meal : meals) {
            DailyMealDto dto = getDailyMeal(meal.getId());
            dtoList.add(dto);
        }

        return dtoList;
    }

    /**
     * 음식 추가
     */
    @Override
    @Transactional
    public DailyMealDto addFood(Long dailyMealId, DailyMealRequestDto.FoodItemDto foodDto) {
        if (dailyMealId == null) {
            throw new IllegalArgumentException("dailyMealId는 필수입니다.");
        }

        DailyMealFoodModel food = new DailyMealFoodModel();
        food.setDailyMealId(dailyMealId);

        // mealName이 있으면 이름으로 조회하여 mealId 설정
        MealDto mealDto = null;
        if (foodDto.getMealName() != null && !foodDto.getMealName().trim().isEmpty()) {
            mealDto = setMealByName(food, foodDto.getMealName());
        } else {
            food.setMealId(foodDto.getMealId());
        }

        food.setCustomMeal(foodDto.getCustomMeal());

        // customMeal인 경우 사용자가 입력한 영양정보 설정
        if (foodDto.getCustomMeal() != null && food.getMealId() == null) {
            food.setCarbs(foodDto.getCarbs());
            food.setPro(foodDto.getPro());
            food.setFat(foodDto.getFat());
        }

        // 영양성분 설정
        applyMealNutrition(food, mealDto);

        dailyMealFoodDao.insert(food);

        return getDailyMeal(dailyMealId);
    }

    /**
     * 음식 수정
     */
    @Override
    @Transactional
    public DailyMealDto updateFood(Long foodId, DailyMealRequestDto.FoodItemDto foodDto) {
        if (foodId == null) {
            throw new IllegalArgumentException("foodId는 필수입니다.");
        }

        DailyMealFoodModel existing = dailyMealFoodDao.selectById(foodId);
        if (existing == null) {
            throw new IllegalArgumentException("해당 음식을 찾을 수 없습니다.");
        }

        // 수정할 필드 업데이트
        // mealName이 있으면 이름으로 조회하여 mealId 설정
        if (foodDto.getMealName() != null && !foodDto.getMealName().trim().isEmpty()) {
            setMealByName(existing, foodDto.getMealName());
        } else if (foodDto.getMealId() != null) {
            existing.setMealId(foodDto.getMealId());
        }
        if (foodDto.getCustomMeal() != null) {
            existing.setCustomMeal(foodDto.getCustomMeal());
        }

        // mealId가 변경된 경우 영양성분 재설정
        if (foodDto.getMealId() != null && !foodDto.getMealId().equals(existing.getMealId())) {
            applyMealNutrition(existing, null);
        }

        // 영양성분 직접 수정
        if (foodDto.getCarbs() != null) {
            existing.setCarbs(foodDto.getCarbs());
        }
        if (foodDto.getPro() != null) {
            existing.setPro(foodDto.getPro());
        }
        if (foodDto.getFat() != null) {
            existing.setFat(foodDto.getFat());
        }

        dailyMealFoodDao.update(existing);

        // 수정된 음식이 속한 DailyMeal 전체 반환
        return getDailyMeal(existing.getDailyMealId());
    }

    /**
     * 음식 삭제
     */
    @Override
    @Transactional
    public void deleteFood(Long foodId) {
        if (foodId == null) {
            throw new IllegalArgumentException("foodId는 필수입니다.");
        }
        dailyMealFoodDao.delete(foodId);
    }

    /**
     * 이미지 업로드
     */
    @Override
    @Transactional
    public String uploadImage(Long dailyMealId, MultipartFile file) {
        if (dailyMealId == null) {
            throw new IllegalArgumentException("dailyMealId는 필수입니다.");
        }

        DailyMealModel meal = dailyMealDao.selectById(dailyMealId);
        if (meal == null) {
            throw new IllegalArgumentException("해당 식사를 찾을 수 없습니다.");
        }

        // 기존 이미지 삭제
        if (meal.getImagePath() != null) {
            fileUploadUtil.deleteFile(meal.getImagePath());
        }

        // 새 이미지 저장
        String savedPath = fileUploadUtil.saveFile(file);

        // DB 업데이트
        meal.setImagePath(savedPath);
        dailyMealDao.update(meal);

        return savedPath;
    }

    /**
     * 이미지 삭제
     */
    @Override
    @Transactional
    public void deleteImage(Long dailyMealId) {
        if (dailyMealId == null) {
            throw new IllegalArgumentException("dailyMealId는 필수입니다.");
        }

        DailyMealModel meal = dailyMealDao.selectById(dailyMealId);
        if (meal != null && meal.getImagePath() != null) {
            fileUploadUtil.deleteFile(meal.getImagePath());
            meal.setImagePath(null);
            dailyMealDao.update(meal);
        }
    }

    /**
     * DailyLog ID로 모든 식사 삭제 (Cascade Delete용)
     */
    @Override
    @Transactional
    public void deleteDailyMealsByDailyLogId(Long dailyLogId) {
        if (dailyLogId == null) {
            return;
        }

        // 1. 해당 일지의 모든 식사 조회
        List<DailyMealModel> meals = dailyMealDao.selectByDailyLogId(dailyLogId);

        // 2. 각 식사에 대해 삭제 수행 (이미지, 음식 포함)
        for (DailyMealModel meal : meals) {
            deleteDailyMeal(meal.getId());
        }
    }

    /**
     * Meal DB에서 영양성분을 조회하여 설정
     */
    private void applyMealNutrition(DailyMealFoodModel food, MealDto meal) {
        // mealId가 있는 경우에만 DB에서 영양정보 조회
        if (food.getMealId() != null) {
            // meal이 이미 제공되지 않았으면 DB에서 조회
            if (meal == null) {
                meal = mealDao.selectById(food.getMealId());
            }

            if (meal == null) {
                throw new IllegalArgumentException("해당 음식을 찾을 수 없습니다. mealId: " + food.getMealId());
            }

            food.setCarbs(meal.getCarbs() != null ? meal.getCarbs() : 0);
            food.setPro(meal.getPro() != null ? meal.getPro() : 0);
            food.setFat(meal.getFat() != null ? meal.getFat() : 0);
        }
    }

    /**
     * mealName으로 Meal을 조회하고 food에 설정
     */
    private MealDto setMealByName(DailyMealFoodModel food, String mealName) {
        if (mealName != null && !mealName.trim().isEmpty()) {
            MealDto meal = mealDao.selectByName(mealName.trim());
            if (meal == null) {
                throw new IllegalArgumentException("해당 이름의 음식을 찾을 수 없습니다: " + mealName);
            }
            food.setMealId(meal.getId());
            return meal; // 조회한 결과를 반환하여 재사용 가능하도록
        }
        return null; // mealName이 없는 경우는 정상 (선택적 파라미터)
    }
}
