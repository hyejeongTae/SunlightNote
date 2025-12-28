package com.sunlightnote.domain.walklog;

import java.util.List;

public interface WalkLogService {

    // 산책 시작 (컨트롤러가 userId 덮어쓰기 하므로 기존 유지)
    WalkLogResponseDto startWalk(WalkLogRequestDto requestDto);

    // 산책 종료 (내 것만)
    WalkLogResponseDto endWalk(Long userId, Long walkLogId);

    // 특정 세션 조회 (내 것만)
    WalkLogResponseDto getWalkLog(Long userId, Long walkLogId);

    // 특정 일지의 세션 목록 (내 것만)
    List<WalkLogResponseDto> getWalkLogsByDailyLogId(Long userId, Long dailyLogId);

    // 세션 삭제 (내 것만)
    void deleteWalkLog(Long userId, Long walkLogId);

    // 하루 전체 산책 합계 (내 일지 기준)
    int getDailyTotalMinutes(Long userId, Long dailyLogId);
}
