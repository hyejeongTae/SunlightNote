package com.sunlightnote.domain.monthlysummary;

import java.time.LocalDate;

public interface MonthlySummaryService {

    // 월간 일지 생성
    public boolean createMonthlySummary(Long userId);

    // 월간 일지 조회
    public MonthlySummaryDto getMonthlySummary(Long userId, LocalDate targetDate);


}
