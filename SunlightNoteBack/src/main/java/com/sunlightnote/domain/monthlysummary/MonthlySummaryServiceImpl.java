package com.sunlightnote.domain.monthlysummary;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sunlightnote.domain.dailylog.DailyLogDao;
import com.sunlightnote.domain.dailylog.DailyLogModel;
import com.sunlightnote.domain.usercharacter.UserCharacterDao;
import com.sunlightnote.domain.usercharacter.UserCharacterModel;
import com.sunlightnote.external.ai.AiService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MonthlySummaryServiceImpl implements MonthlySummaryService {

    private final MonthlySummaryDao monthlySummaryDao;
    private final UserCharacterDao userCharacterDao;
    private final DailyLogDao dailyLogDao;
    private final AiService aiService;

    public MonthlySummaryServiceImpl(MonthlySummaryDao monthlySummaryDao, UserCharacterDao userCharacterDao,
            DailyLogDao dailyLogDao, AiService aiService) {
        this.monthlySummaryDao = monthlySummaryDao;
        this.userCharacterDao = userCharacterDao;
        this.dailyLogDao = dailyLogDao;
        this.aiService = aiService;
    }

    // 월간 일지 생성
    @Transactional
    @Override
    public boolean createMonthlySummary(Long userId) {
        // 오늘 날짜에서 년,월 추출
        LocalDate today = LocalDate.now();
        int year = today.getYear();
        int month = today.getMonthValue();

        // 내 메인 캐릭터 정보 조회
        UserCharacterModel userCharacter = userCharacterDao.getUserCharacterId(userId);
        String characterType = userCharacter.getCharacterType();

        // 1. DB에서 마지막으로 생성된 monthly summary 확인
        MonthlySummaryDto lastSummary = monthlySummaryDao.getLatestMonthlySummary(userId);

        // 2. 마지막 생성된 monthly summary와 비교해 생성되어야하는 달인지 확인
        // 2-1. 생성된 monthly가 하나도 없으면 1개만 설정되도록 처리
        boolean justOne = false;
        if (lastSummary == null) {
            justOne = true;
        }
        // 2-2. 마지막 생성된 monthly가 이번 달-1이면 생성 불가
        if (lastSummary != null) {
            if (lastSummary.getYear() == year && lastSummary.getMonth() == month - 1) {
                return false;
            }
        }

        // 3. 작성해야하는 달 동안 진행
        // 3-1. 시작해야하는 달 결정
        LocalDate start;
        if (lastSummary == null) {
            // 마지막 요약이 없으면 지난달부터 시작
            start = today.minusMonths(1).withDayOfMonth(1);
        } else {
            // 마지막 요약이 있으면 그 다음 달부터 시작
            start = LocalDate.of(lastSummary.getYear(), lastSummary.getMonth(), 1).plusMonths(1);
        }

        // 3-2. 끝나야하는 달 결정 (지난달)
        LocalDate end = today.minusMonths(1).withDayOfMonth(1);

        // 3-3. while 활용해서 3-2까지 반복되도록

        for (LocalDate date = start; !date.isAfter(end); date = date.plusMonths(1)) {
            // 해당 월의 시작일과 종료일 계산
            LocalDate monthStart = date.withDayOfMonth(1);
            LocalDate monthEnd = date.withDayOfMonth(date.lengthOfMonth());

            // 해당 월 데일리 일지 조회
            List<DailyLogModel> monthlyLogs = dailyLogDao.findByUserIdAndDateRange(userId, monthStart, monthEnd);

            // 3-3-0. 감정 개수 카운트 및 연속성 판단
            // emotion map 초기화
            Map<Integer, String> emotionMap = new HashMap<>();
            int happyCount = 0, normalCount = 0, tiredCount = 0; // 감정 전체 개수
            int happyStreak = 1, normalStreak = 1, tiredStreak = 1; // 최장 감정 연속 일수 판단을 위한 연속성 카운트
            int happyRepeatedCount = 0, normalRepeatedCount = 0, tiredRepeatedCount = 0; // streak 횟수%3==0일 때마다 카운트 +1
            String previousEmotion = null;
            LocalDate previousDate = null;

            for (DailyLogModel d : monthlyLogs) {
                switch (d.getEmotion()) {
                    case "happy" -> {
                        happyCount++;
                        emotionMap.put(d.getDate().getDayOfMonth(), "happy");
                    }
                    case "normal" -> {
                        normalCount++;
                        emotionMap.put(d.getDate().getDayOfMonth(), "normal");
                    }
                    case "tired" -> {
                        tiredCount++;
                        emotionMap.put(d.getDate().getDayOfMonth(), "tired");
                    }
                }

                if (previousEmotion != null) {
                    if (d.getEmotion().equals(previousEmotion) && d.getDate().equals(previousDate.plusDays(1))) {
                        switch (d.getEmotion()) {
                            case "happy" -> {
                                happyStreak++;
                                if (happyStreak % 3 == 0) {
                                    happyRepeatedCount++;
                                }
                            }
                            case "normal" -> {
                                normalStreak++;
                                if (normalStreak % 3 == 0) {
                                    normalRepeatedCount++;
                                }
                            }
                            case "tired" -> {
                                tiredStreak++;
                                if (tiredStreak % 3 == 0) {
                                    tiredRepeatedCount++;
                                }
                            }
                        }
                    } else {
                        if (d.getEmotion().equals("happy"))
                            happyStreak = 1;
                        else if (d.getEmotion().equals("normal"))
                            normalStreak = 1;
                        else
                            tiredStreak = 1;
                    }
                }

                previousEmotion = d.getEmotion();
                previousDate = d.getDate();

            }

            String emotionMapJson = transferToJson(emotionMap);

            // AI 서비스를 사용하여 monthlycomment 자동 생성
            String monthlyType = "";
            if (monthlyLogs.isEmpty()) {
                monthlyType = "NO_DATA";
            } else if (monthlyLogs.size() < 5) {
                monthlyType = "INSUFFICIENT_DATA";
            } else if (happyCount >= 20 || normalCount >= 20 || tiredCount >= 20) {
                monthlyType = "STRONG";
            } else if (happyRepeatedCount > 0 || normalRepeatedCount > 0 || tiredRepeatedCount > 0) {
                monthlyType = "POINT";
            } else {
                monthlyType = "NORMAL";
            }

            String generatedMonthlyComment = aiService.generateMonthlySummary(monthlyType, characterType);

            // 3-4. 생성된 월간 일지 DB에 저장
            MonthlySummaryModel newSummary = new MonthlySummaryModel();
            newSummary.id = null;
            newSummary.userId = userId;
            newSummary.year = date.getYear();
            newSummary.month = date.getMonthValue();
            newSummary.emotionMap = emotionMapJson;
            newSummary.monthlyComment = generatedMonthlyComment;
            newSummary.createdAt = null;
            newSummary.updatedAt = null;

            int result = monthlySummaryDao.insertMonthlySummary(newSummary);

            if (result == 0) {
                return false;
            }
        }
        // 모든 생성 정상 동작
        return true;
    }

    public String transferToJson(Map<Integer, String> emotionMap) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.writeValueAsString(emotionMap);
        } catch (Exception e) {
            System.out.println("어쩌냐,,");
            e.printStackTrace();
            return "{}";
        }
    }

    // 월간 일지 조회
    @Override
    public MonthlySummaryDto getMonthlySummary(Long userId, LocalDate targetDate) {
        int year = targetDate.getYear();
        int month = targetDate.getMonthValue();

        MonthlySummaryModel result = monthlySummaryDao.getMonthlySummary(userId, year, month);

        MonthlySummaryDto dto = new MonthlySummaryDto();
        dto.setUserId(userId);
        dto.setYear(year);
        dto.setMonth(month);

        if (result == null) {
            // 요약이 없으면 실시간으로 계산해서 반환
            LocalDate start = LocalDate.of(year, month, 1);
            LocalDate end = start.withDayOfMonth(start.lengthOfMonth());
            List<DailyLogModel> monthlyLogs = dailyLogDao.findByUserIdAndDateRange(userId, start, end);

            String emotionMapJson = generateEmotionMapJson(monthlyLogs);

            dto.setId(null);
            dto.setEmotionMap(emotionMapJson);
            dto.setMonthlyComment(null); // 아직 생성 안됨
            dto.setCreatedAt(null);
            dto.setUpdatedAt(null);
        } else {
            dto.setId(result.id);
            dto.setEmotionMap(result.emotionMap);
            dto.setMonthlyComment(result.monthlyComment);
            dto.setCreatedAt(null); // Model에 getter가 없어서 null 처리 유지
            dto.setUpdatedAt(null);
        }

        return dto;
    }

    private String generateEmotionMapJson(List<DailyLogModel> monthlyLogs) {
        Map<Integer, String> emotionMap = new HashMap<>();

        for (DailyLogModel d : monthlyLogs) {
            if (d.getEmotion() != null) {
                emotionMap.put(d.getDate().getDayOfMonth(), d.getEmotion());
            }
        }

        return transferToJson(emotionMap);
    }
}
