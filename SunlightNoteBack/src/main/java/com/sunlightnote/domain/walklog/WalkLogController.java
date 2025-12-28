package com.sunlightnote.domain.walklog;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.sunlightnote.global.security.SecurityUtil;

@RestController
@RequestMapping("/api")
public class WalkLogController {

    private final WalkLogService walkLogService;

    public WalkLogController(WalkLogService walkLogService) {
        this.walkLogService = walkLogService;
    }

    /** 산책 시작 */
    @PostMapping("/walk-logs/start")
    public ResponseEntity<WalkLogResponseDto> startWalk(@RequestBody WalkLogRequestDto requestDto) {
        Long userId = SecurityUtil.GetCurrentUserId();

        requestDto.setUserId(userId);

        WalkLogResponseDto response = walkLogService.startWalk(requestDto);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /** 산책 종료 */
    @PutMapping("/walk-logs/{walkLogId}/end")
    public ResponseEntity<WalkLogResponseDto> endWalk(@PathVariable Long walkLogId) {
        Long userId = SecurityUtil.GetCurrentUserId();
        WalkLogResponseDto response = walkLogService.endWalk(userId, walkLogId);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    /** 특정 세션 조회 */
    @GetMapping("/walk-logs/{walkLogId}")
    public ResponseEntity<WalkLogResponseDto> getWalkLog(@PathVariable Long walkLogId) {
        Long userId = SecurityUtil.GetCurrentUserId();
        WalkLogResponseDto response = walkLogService.getWalkLog(userId, walkLogId);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    /** 특정 일지의 산책 세션 목록 */
    @GetMapping("/daily-logs/{dailyLogId}/walk-logs")
    public ResponseEntity<List<WalkLogResponseDto>> getWalkLogsByDailyLogId(@PathVariable Long dailyLogId) {
        Long userId = SecurityUtil.GetCurrentUserId();
        List<WalkLogResponseDto> list = walkLogService.getWalkLogsByDailyLogId(userId, dailyLogId);
        return new ResponseEntity<>(list, HttpStatus.OK);
    }

    /** 하루 전체 산책합계 조회 */
    @GetMapping("/daily-logs/{dailyLogId}/walk-summary")
    public ResponseEntity<Map<String, Object>> getWalkSummary(@PathVariable Long dailyLogId) {
        Long userId = SecurityUtil.GetCurrentUserId();
        int totalMinutes = walkLogService.getDailyTotalMinutes(userId, dailyLogId);

        Map<String, Object> body = new HashMap<>();
        body.put("totalWalkMinutes", totalMinutes);
        return new ResponseEntity<>(body, HttpStatus.OK);
    }

    @DeleteMapping("/walk-logs/{walkLogId}")
    public ResponseEntity<Void> deleteWalkLog(@PathVariable Long walkLogId) {
        Long userId = SecurityUtil.GetCurrentUserId();
        walkLogService.deleteWalkLog(userId, walkLogId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

}
