package com.sunlightnote.domain.meal;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class MealServiceImpl implements MealService {

	private final MealDao mealDao;

	@Autowired
	public MealServiceImpl(MealDao mealDao) {
		this.mealDao = mealDao;
	}

	@Override
	public int createMeal(MealDto meal) {
		return mealDao.insertMeal(meal);
	}

	@Override
	public int updateMeal(MealDto meal) {
		if (meal.getId() == null) {
			throw new IllegalArgumentException("수정 시 id는 필수입니다.");
		}
		return mealDao.updateMeal(meal);
	}

	@Override
	public int deleteMeal(Long id) {
		if (id == null) {
			throw new IllegalArgumentException("삭제 시 id는 필수입니다.");
		}
		return mealDao.deleteMeal(id);
	}

	@Override
	public MealDto getMeal(Long id) {
		if (id == null) {
			throw new IllegalArgumentException("조회 시 id는 필수입니다.");
		}
		MealDto meal = mealDao.selectById(id);
		if (meal == null) {
			throw new IllegalArgumentException("해당 ID의 식사를 찾을 수 없습니다: " + id);
		}
		return meal;
	}

	@Override
	public List<MealDto> getAllMeals() {
		return mealDao.selectAll();
	}

}
