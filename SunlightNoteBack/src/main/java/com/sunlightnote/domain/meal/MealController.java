package com.sunlightnote.domain.meal;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;

@RestController
@RequestMapping("/api/meals")
public class MealController {

    private final MealService mealService;

    @Autowired
    public MealController(MealService mealService) {
        this.mealService = mealService;
    }

    // 전체 조회
    @GetMapping
    public ResponseEntity<List<MealDto>> listAll() {
        List<MealDto> list = mealService.getAllMeals();
        return new ResponseEntity<>(list, HttpStatus.OK);
    }

    // 단건 조회
    @GetMapping("/{id}")
    public ResponseEntity<MealDto> detail(@PathVariable("id") Long id) {
        MealDto meal = mealService.getMeal(id);
        return ResponseEntity.ok(meal);
    }

    // 등록
    @PostMapping
    public ResponseEntity<MealDto> create(@RequestBody MealDto meal) {
        mealService.createMeal(meal);
        MealDto created = mealService.getMeal(meal.getId());
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    // 수정
    @PutMapping("/{id}")
    public ResponseEntity<MealDto> update(@PathVariable("id") Long id,
            @RequestBody MealDto meal) {
        meal.setId(id);
        mealService.updateMeal(meal);
        MealDto updated = mealService.getMeal(id);
        return ResponseEntity.ok(updated);
    }

    // 삭제
    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable("id") Long id) {
        mealService.deleteMeal(id);
        return new ResponseEntity<>("deleted", HttpStatus.NO_CONTENT);
    }
}
