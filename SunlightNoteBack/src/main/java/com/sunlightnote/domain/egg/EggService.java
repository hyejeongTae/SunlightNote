package com.sunlightnote.domain.egg;


import java.time.LocalDate;
import java.util.Map;

public interface EggService {

    //내 알 조회
    public EggDto checkMyEgg(Long userId);

    //데일리로그 완성도 체크 및 알 관련 처리(부화 또는 지급)
    public int checkEgg(Long userId);

    //설문 설문조사 결과에 따른 알 지급
    public String giveEggBySurvey(Long userId, int mealCount, int sleepCount, int walkCount, int waterCount);

    //알 바로 부화
    public int directlyHatch(Long userId);
}
