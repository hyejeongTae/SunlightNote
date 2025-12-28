package com.sunlightnote.domain.weeklysummary;

import com.sunlightnote.domain.dailylog.DailyLogDao;
import com.sunlightnote.domain.dailylog.DailyLogModel;
import com.sunlightnote.domain.dailymeal.food.DailyMealFoodDao;
import com.sunlightnote.domain.dailymeal.food.DailyMealFoodModel;
import com.sunlightnote.domain.dailymeal.meal.DailyMealDao;
import com.sunlightnote.domain.dailymeal.meal.DailyMealModel;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class WeeklySummaryServiceImpl implements WeeklySummaryService {

    private final DailyLogDao dailyLogDao;
    private final DailyMealDao dailyMealDao;
    private final DailyMealFoodDao dailyMealFoodDao;

    public WeeklySummaryServiceImpl(DailyLogDao dailyLogDao, DailyMealDao dailyMealDao,
            DailyMealFoodDao dailyMealFoodDao) {
        this.dailyLogDao = dailyLogDao;
        this.dailyMealDao = dailyMealDao;
        this.dailyMealFoodDao = dailyMealFoodDao;
    }

    // 주간 데일리 요약 코멘트 조회
    @Override
    public Map<Integer, String> getDailyShort(Long userId, int year, int month, int day) {
        // 1. 해당 주의 시작일과 종료일 계산
        LocalDate end = LocalDate.of(year, month, day);
        LocalDate start = end.minusDays(6);

        // 반환할 데일리 요약 코멘트 리스트 <날짜, 코멘트>
        Map<Integer, String> dailyShortList = new HashMap<>();

        LocalDate dailyDate = start; // 표시할 주의 하루하루 날짜
        for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
            DailyLogModel daily = dailyLogDao.findByUserIdAndDate(userId, d);
            if (daily != null && daily.getCommentShort() != null) {
                dailyShortList.put(d.getDayOfMonth(), daily.getCommentShort());
            }
        }
        System.out.println(dailyShortList.size());
        return dailyShortList;
    }

    // 주간 분석 데이터 조회
    @Override
    public List<Map<Integer, Integer>> getWeeklyAnalysis(Long userId, int year, int month, int day) {
        // 1. 해당 주의 시작일과 종료일 계산
        LocalDate end = LocalDate.of(year, month, day);
        LocalDate start = end.minusDays(6);

        // 2. 여기서 dailyLogDao를 사용하여 해당 주의 데일리 로그를 조회 및 분석 데이터 도출
        // -> 주간 타입별 값 합산 리스트 메서드로 이동
        return getWeeklyTypeList(userId, start, end);
    }

    // 주간 타입별 값 합산 리스트 메서드
    private List<Map<Integer, Integer>> getWeeklyTypeList(Long userId, LocalDate start, LocalDate end) {

        // 분석 데이터 맵 리스트
        List<Map<Integer, Integer>> weeklyAnalysis = new ArrayList<>();
        Map<Integer, Integer> sleepAnalysis = new HashMap<>();
        Map<Integer, Integer> waterAnalysis = new HashMap<>();
        Map<Integer, Integer> walkAnalysis = new HashMap<>();
        Map<Integer, Integer> carbAnalysis = new HashMap<>();
        Map<Integer, Integer> proAnalysis = new HashMap<>();
        Map<Integer, Integer> fatAnalysis = new HashMap<>();

        // 일주일치 데이터 수집
        // 식단 데이터 미리 불러오기
        List<DailyMealModel> mealList = dailyMealDao.findByUserIdAndDateRange(userId, start, end);

        for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
            // 그 외 데일리 로그 항목 가져오기
            DailyLogModel value = dailyLogDao.findByUserIdAndDate(userId, d);
            if (value == null)
                continue;

            // 현재 날짜
            int targetDay = d.getDayOfMonth();
            // 일일 영양소 추출할 변수
            int dailyCarbSum = 0;
            int dailyProSum = 0;
            int dailyFatSum = 0;

            // 식단 필터링
            List<DailyMealModel> dailyMeals = dailyMealDao.selectByDailyLogId(value.getId());
            for (DailyMealModel meal : dailyMeals) {
                Long dailyMealId = meal.getId();
                List<DailyMealFoodModel> foods = dailyMealFoodDao.selectByDailyMealId(dailyMealId);
                for (DailyMealFoodModel food : foods) {
                    dailyCarbSum += food.getCarbs();
                    dailyProSum += food.getPro();
                    dailyFatSum += food.getFat();
                }
            }

            sleepAnalysis.put(targetDay, value != null ? value.getSleepMinutes() : 0);
            waterAnalysis.put(targetDay, value != null ? value.getWaterIntakeCup() : 0);
            walkAnalysis.put(targetDay, value != null ? value.getTotalWalkMinutes() : 0);

            if (dailyCarbSum == 0 && dailyProSum == 0 && dailyFatSum == 0) {
                carbAnalysis.put(targetDay, 0);
                proAnalysis.put(targetDay, 0);
                fatAnalysis.put(targetDay, 0);
            } else {
                carbAnalysis.put(targetDay, dailyCarbSum);
                proAnalysis.put(targetDay, dailyProSum);
                fatAnalysis.put(targetDay, dailyFatSum);
            }
        }

        // 항목 삽입
        weeklyAnalysis.add(sleepAnalysis);
        weeklyAnalysis.add(waterAnalysis);
        weeklyAnalysis.add(walkAnalysis);
        weeklyAnalysis.add(carbAnalysis);
        weeklyAnalysis.add(proAnalysis);
        weeklyAnalysis.add(fatAnalysis);

        return weeklyAnalysis;
    }
}