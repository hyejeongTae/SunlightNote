package com.sunlightnote.domain.monthlysummary;

import com.sunlightnote.global.security.SecurityUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/monthly-summaries")
public class MonthlySummaryController {

    private final MonthlySummaryService monthlySummaryService;

    public MonthlySummaryController(MonthlySummaryService monthlySummaryService) {
        this.monthlySummaryService = monthlySummaryService;
    }

    // 월간 요약 생성
    @PostMapping
    public ResponseEntity<?> createMonthlySummary() {
        Long userId = SecurityUtil.GetCurrentUserId();
        boolean result = monthlySummaryService.createMonthlySummary(userId);
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    // 월간 조회
    @GetMapping("/{targetDate}")
    public ResponseEntity<?> getMonthlySummary(@PathVariable LocalDate targetDate) {
        Long userId = SecurityUtil.GetCurrentUserId();
        MonthlySummaryDto result = monthlySummaryService.getMonthlySummary(userId, targetDate);
        return new ResponseEntity<MonthlySummaryDto>(result, HttpStatus.OK);
    }
}
