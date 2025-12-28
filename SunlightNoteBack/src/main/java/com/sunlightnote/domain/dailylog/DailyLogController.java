package com.sunlightnote.domain.dailylog;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sunlightnote.global.security.SecurityUtil;

@RestController
@RequestMapping("/api/daily-logs")
public class DailyLogController {

	private final DailyLogService dailyLogService;

	@Autowired
	public DailyLogController(DailyLogService dailyLogService) {
		this.dailyLogService = dailyLogService;
	}

	// 데일리일지 조회 - 날짜기준
	@GetMapping
	public ResponseEntity<DailyLogResponseDto> getDailyLog(
			@RequestParam LocalDate date // 선택된 날짜
	) {
		Long userId = SecurityUtil.GetCurrentUserId();
		DailyLogResponseDto dto = dailyLogService.getDailyLog(userId, date);
		return ResponseEntity.ok(dto);
	}

	// 데일리일지 생성
	@PostMapping
	public ResponseEntity<DailyLogResponseDto> createDailyLog(
			@RequestBody DailyLogRequestDto requestDto) {
		Long userId = SecurityUtil.GetCurrentUserId();
		DailyLogResponseDto dto = dailyLogService.createDailyLog(userId, requestDto);
		return ResponseEntity.status(HttpStatus.CREATED).body(dto);
	}

	// 데일리일지 수정
	@PutMapping("/{dailyLogId}")
	public ResponseEntity<DailyLogResponseDto> updateDailyLog(
			@PathVariable Long dailyLogId,
			@RequestBody DailyLogRequestDto requestDto) {
		Long userId = SecurityUtil.GetCurrentUserId();
		DailyLogResponseDto dto = dailyLogService.updateDailyLog(userId, dailyLogId, requestDto);
		return ResponseEntity.ok(dto);
	}

	// 데일리일지 삭제
	@DeleteMapping("/{dailyLogId}")
	public ResponseEntity<Void> deleteDailyLog(
			@PathVariable Long dailyLogId) {
		Long userId = SecurityUtil.GetCurrentUserId();
		dailyLogService.deleteDailyLog(userId, dailyLogId);
		return ResponseEntity.noContent().build();
	}
}
