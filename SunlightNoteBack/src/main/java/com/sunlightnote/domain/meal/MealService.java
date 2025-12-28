package com.sunlightnote.domain.meal;

import java.util.List;

public interface MealService {

    int createMeal(MealDto meal);

    int updateMeal(MealDto meal);

    int deleteMeal(Long id);

    MealDto getMeal(Long id);

    List<MealDto> getAllMeals();

}