package com.sunlightnote.domain.meal;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MealDao {
    int insertMeal(MealDto meal);

    int updateMeal(MealDto meal);

    int deleteMeal(Long id);

    List<MealDto> selectAll();

    MealDto selectById(Long id);

    MealDto selectByName(String name);

}
