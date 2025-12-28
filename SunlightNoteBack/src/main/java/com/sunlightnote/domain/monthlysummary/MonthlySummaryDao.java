package com.sunlightnote.domain.monthlysummary;

import com.sunlightnote.domain.character.CharacterDto;
import com.sunlightnote.domain.dailylog.DailyLogResponseDto;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface MonthlySummaryDao {

    //월간 일지 생성
    //가장 최근 생성된 월간 일지 조회
    public MonthlySummaryDto getLatestMonthlySummary(Long userId);

    //월간 일지 생성
    public int insertMonthlySummary(MonthlySummaryModel monthlySummaryDto);


    //월간 일지 조회
    public MonthlySummaryModel getMonthlySummary(Long userId, int year, int month);
}
