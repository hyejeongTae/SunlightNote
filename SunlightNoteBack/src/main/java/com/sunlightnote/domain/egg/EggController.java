package com.sunlightnote.domain.egg;

import com.sunlightnote.global.security.SecurityUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/egg")
public class EggController {

    private final EggService eggService;
    public EggController(EggService eggService) {
        this.eggService = eggService;
    }

    //내 알 조회(1개만 조회될 것)
    @GetMapping
    public ResponseEntity<?> getMyEgg() {
        Long userId= SecurityUtil.GetCurrentUserId();
        return new ResponseEntity<EggDto>(eggService.checkMyEgg(userId), HttpStatus.OK);
    }

    //데일리로그 완성도 체크 및 알 관련 처리(부화 또는 지급)
    @PostMapping
    public ResponseEntity<?> checkEgg() {
        Long userId= SecurityUtil.GetCurrentUserId();
        // 0: 7일 안 채워짐, 1: 알 부화, 2: 알 지급
        int result = eggService.checkEgg(userId);
        return new ResponseEntity<Integer>(result, HttpStatus.OK);
    }

    //설문 설문조사 결과에 따른 알 지급
    @PostMapping("/survey")
    public ResponseEntity<?> giveEggBySurvey(@RequestBody Map<String, Integer> input){
        Long userId= SecurityUtil.GetCurrentUserId();
        int mealCount = input.get("mealCount");
        int sleepCount = input.get("sleepCount");
        int walkCount = input.get("walkCount");
        int waterCount = input.get("waterCount");
        String result = eggService.giveEggBySurvey(userId, mealCount, sleepCount, walkCount, waterCount);
        return new ResponseEntity<String>(result, HttpStatus.OK);
    }

    @PostMapping("/hatch")
    public ResponseEntity<?> directlyHatch() {
        Long userId = SecurityUtil.GetCurrentUserId();
        int result = eggService.directlyHatch(userId);
        return new ResponseEntity<Integer>(result, HttpStatus.OK);
        //1: 부화 성공, 0: 부화 실패
    }
}
