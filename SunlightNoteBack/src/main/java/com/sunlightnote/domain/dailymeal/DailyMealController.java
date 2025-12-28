package com.sunlightnote.domain.dailymeal;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.sunlightnote.domain.dailymeal.meal.DailyMealDto;

@RestController
@RequestMapping("/api/daily-meals")
public class DailyMealController {

    private final DailyMealService dailyMealService;

    @Autowired
    public DailyMealController(DailyMealService dailyMealService) {
        this.dailyMealService = dailyMealService;
    }

    /**
     * 식사 생성 (음식 포함)
     */
    @PostMapping
    public ResponseEntity<DailyMealDto> createDailyMeal(@RequestBody DailyMealRequestDto request) {
        DailyMealDto created = dailyMealService.createDailyMeal(request);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    /**
     * 식사 조회 (음식 포함)
     */
    @GetMapping("/{id}")
    public ResponseEntity<DailyMealDto> getDailyMeal(@PathVariable("id") Long id) {
        DailyMealDto dto = dailyMealService.getDailyMeal(id);
        return new ResponseEntity<>(dto, HttpStatus.OK);
    }

    /**
     * DailyLog의 모든 식사 조회
     * GET /api/daily-meals?dailyLogId=1
     */
    @GetMapping
    public ResponseEntity<List<DailyMealDto>> getDailyMealsByDailyLogId(
            @RequestParam("dailyLogId") Long dailyLogId) {
        List<DailyMealDto> meals = dailyMealService.getDailyMealsByDailyLogId(dailyLogId);
        return new ResponseEntity<>(meals, HttpStatus.OK);
    }

    /**
     * 식사 수정
     */
    @PutMapping("/{id}")
    public ResponseEntity<DailyMealDto> updateDailyMeal(
            @PathVariable("id") Long id,
            @RequestBody DailyMealRequestDto request) {
        DailyMealDto updated = dailyMealService.updateDailyMeal(id, request);
        return new ResponseEntity<>(updated, HttpStatus.OK);
    }

    /**
     * 식사 삭제
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDailyMeal(@PathVariable("id") Long id) {
        dailyMealService.deleteDailyMeal(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * 음식 추가
     */
    @PostMapping("/{id}/foods")
    public ResponseEntity<DailyMealDto> addFood(
            @PathVariable("id") Long dailyMealId,
            @RequestBody DailyMealRequestDto.FoodItemDto food) {
        DailyMealDto updated = dailyMealService.addFood(dailyMealId, food);
        return new ResponseEntity<>(updated, HttpStatus.OK);
    }

    /**
     * 음식 수정
     */
    @PutMapping("/foods/{foodId}")
    public ResponseEntity<DailyMealDto> updateFood(
            @PathVariable("foodId") Long foodId,
            @RequestBody DailyMealRequestDto.FoodItemDto food) {
        DailyMealDto updated = dailyMealService.updateFood(foodId, food);
        return new ResponseEntity<>(updated, HttpStatus.OK);
    }

    /**
     * 음식 삭제
     */
    @DeleteMapping("/foods/{foodId}")
    public ResponseEntity<Void> deleteFood(@PathVariable("foodId") Long foodId) {
        dailyMealService.deleteFood(foodId);
        return ResponseEntity.noContent().build();
    }

    /**
     * 이미지 업로드
     */
    @PostMapping("/{id}/image")
    public ResponseEntity<Map<String, String>> uploadImage(
            @PathVariable("id") Long id,
            @RequestParam("file") MultipartFile file) {
        String imagePath = dailyMealService.uploadImage(id, file);

        Map<String, String> response = new HashMap<>();
        response.put("imagePath", imagePath);
        String filename = imagePath.substring(imagePath.lastIndexOf("/") + 1);
        response.put("imageUrl", "/uploads/dailymeal/" + filename);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    /**
     * 이미지 삭제
     */
    @DeleteMapping("/{id}/image")
    public ResponseEntity<Void> deleteImage(@PathVariable("id") Long id) {
        dailyMealService.deleteImage(id);
        return ResponseEntity.noContent().build();
    }
}
