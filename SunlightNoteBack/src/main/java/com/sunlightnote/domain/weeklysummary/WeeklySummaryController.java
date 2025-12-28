package com.sunlightnote.domain.weeklysummary;

import com.sunlightnote.global.security.SecurityUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/weekly-summary")
public class WeeklySummaryController {

    private final WeeklySummaryService weeklySummaryService;

    public WeeklySummaryController(WeeklySummaryService weeklySummaryService) {
        this.weeklySummaryService = weeklySummaryService;
    }

    // 데일리 요약 코멘트 조회 (오늘 기준 7일) => 프론트 단에서 전에 버튼 누르면 오늘 기준 7일 전 날짜가 들어오도록 설계
    @GetMapping("/{year}/{month}/{day}/short")
    public ResponseEntity<?> getWeeklyShort(@PathVariable int year, @PathVariable int month, @PathVariable int day) {
        Long userId= SecurityUtil.GetCurrentUserId();
        Map<Integer, String> result = weeklySummaryService.getDailyShort(userId, year, month, day);
        return new ResponseEntity<Map<Integer, String>>(result, HttpStatus.OK);
    }


    //weekly 분석 페이지(오늘 기준 7일)
    @GetMapping("/{year}/{month}/{day}/analysis")
    public ResponseEntity<?> getWeeklySummary(@PathVariable int year, @PathVariable int month, @PathVariable int day) {
        Long userId= SecurityUtil.GetCurrentUserId();
        //result.get(x) => 0: 수면, 1: 물 섭취량, 2: 산책 시간, 3: 탄수화물 점수, 4: 단백질 점수, 5: 지방 점수
        //map<integer,integer> => [7일날짜][각 항목별 데이터]
        List<Map<Integer, Integer>> result = weeklySummaryService.getWeeklyAnalysis(userId, year, month, day);
        return new ResponseEntity<List<Map<Integer, Integer>>>(result, HttpStatus.OK);
    }


}
