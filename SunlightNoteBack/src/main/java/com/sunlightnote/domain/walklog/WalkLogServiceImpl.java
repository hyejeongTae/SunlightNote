package com.sunlightnote.domain.walklog;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sunlightnote.domain.dailylog.DailyLogDao;
import com.sunlightnote.domain.dailylog.DailyLogModel;

/*
 * 산책 기록 서비스 구현
 * 규칙1: DailyLog 없으면 산책 시작 시 자동 생성
 * 규칙2: 하루 총 산책 시간은 항상 daily_log.total_walk_minutes를 단일 기준으로 삼고
 *        WalkLog는 이 값을 자동으로 맞춰 주는 보조 데이터이며
 *        사용자가 DailyLog에서 수정하면 그게 최종값
 */
@Service
public class WalkLogServiceImpl implements WalkLogService {

    private final WalkLogDao walkLogDao;
    private final DailyLogDao dailyLogDao;

    @Autowired
    public WalkLogServiceImpl(WalkLogDao walkLogDao, DailyLogDao dailyLogDao) {
        this.walkLogDao = walkLogDao;
        this.dailyLogDao = dailyLogDao;
    }

    @Override
    @Transactional
    public WalkLogResponseDto startWalk(WalkLogRequestDto requestDto) {
        if (requestDto == null)
            throw new IllegalArgumentException("REQUEST_REQUIRED");
        if (requestDto.getUserId() == null)
            throw new IllegalArgumentException("USER_ID_REQUIRED");
        if (requestDto.getDate() == null)
            throw new IllegalArgumentException("DATE_REQUIRED");

        Long userId = requestDto.getUserId();
        LocalDate date = requestDto.getDate();

        // 1) 해당 날짜 DailyLog 조회 (없으면 생성)
        DailyLogModel dailyLog = dailyLogDao.findByUserIdAndDate(userId, date);

        if (dailyLog == null) {
            dailyLog = new DailyLogModel();
            dailyLog.setUserId(userId);
            dailyLog.setDate(date);
            dailyLog.setTotalWalkMinutes(0);
            dailyLogDao.insert(dailyLog);
        }

        // 2) 산책 세션 생성
        WalkLogModel walkLog = new WalkLogModel();
        walkLog.setDailyLogId(dailyLog.getId());
        walkLog.setUserId(userId);
        walkLog.setStartTime(LocalDateTime.now());
        walkLog.setEndTime(null);
        walkLog.setDurationMinutes(null);

        walkLogDao.insert(walkLog);

        return WalkLogResponseDto.fromModel(walkLog);
    }

    @Override
    @Transactional
    public WalkLogResponseDto endWalk(Long userId, Long walkLogId) {
        if (userId == null)
            throw new IllegalArgumentException("USER_ID_REQUIRED");
        if (walkLogId == null)
            throw new IllegalArgumentException("WALK_LOG_ID_REQUIRED");

        // ✅ 내 세션만 조회
        WalkLogModel walkLog = walkLogDao.selectByIdAndUserId(walkLogId, userId);
        if (walkLog == null)
            throw new IllegalArgumentException("WALK_LOG_NOT_FOUND_OR_FORBIDDEN");

        if (walkLog.getEndTime() != null)
            throw new IllegalStateException("WALK_ALREADY_ENDED");

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime limitTime = walkLog.getStartTime().plusHours(10);
        LocalDateTime endTime = now.isAfter(limitTime) ? limitTime : now;

        int durationMinutes = (int) Duration.between(walkLog.getStartTime(), endTime).toMinutes();

        walkLog.setEndTime(endTime);
        walkLog.setDurationMinutes(durationMinutes);

        walkLogDao.update(walkLog);

        // DailyLog 누적
        DailyLogModel dailyLog = dailyLogDao.findById(walkLog.getDailyLogId());
        if (dailyLog != null) {
            // (선택) 엄밀히 하려면 dailyLog.getUserId() == userId 확인
            int current = dailyLog.getTotalWalkMinutes();
            dailyLog.setTotalWalkMinutes(current + durationMinutes);
            dailyLogDao.update(dailyLog);
        }

        return WalkLogResponseDto.fromModel(walkLog);
    }

    @Override
    public WalkLogResponseDto getWalkLog(Long userId, Long walkLogId) {
        if (userId == null)
            throw new IllegalArgumentException("USER_ID_REQUIRED");
        if (walkLogId == null)
            throw new IllegalArgumentException("WALK_LOG_ID_REQUIRED");

        WalkLogModel model = walkLogDao.selectByIdAndUserId(walkLogId, userId);
        if (model == null)
            throw new IllegalArgumentException("WALK_LOG_NOT_FOUND_OR_FORBIDDEN");

        return WalkLogResponseDto.fromModel(model);
    }

    @Override
    public List<WalkLogResponseDto> getWalkLogsByDailyLogId(Long userId, Long dailyLogId) {
        if (userId == null)
            throw new IllegalArgumentException("USER_ID_REQUIRED");
        if (dailyLogId == null)
            throw new IllegalArgumentException("DAILY_LOG_ID_REQUIRED");

        // ✅ dailyLogId가 내 것인지 검증
        DailyLogModel dailyLog = dailyLogDao.findById(dailyLogId);
        if (dailyLog == null)
            throw new IllegalArgumentException("DAILY_LOG_NOT_FOUND");
        if (!userId.equals(dailyLog.getUserId()))
            throw new IllegalArgumentException("DAILY_LOG_FORBIDDEN");

        return walkLogDao.selectByDailyLogId(dailyLogId)
                .stream()
                .map(WalkLogResponseDto::fromModel)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteWalkLog(Long userId, Long walkLogId) {
        if (userId == null)
            throw new IllegalArgumentException("USER_ID_REQUIRED");
        if (walkLogId == null)
            throw new IllegalArgumentException("WALK_LOG_ID_REQUIRED");

        WalkLogModel walkLog = walkLogDao.selectByIdAndUserId(walkLogId, userId);
        if (walkLog == null)
            throw new IllegalArgumentException("WALK_LOG_NOT_FOUND_OR_FORBIDDEN");

        // daily total 차감
        if (walkLog.getDurationMinutes() != null && walkLog.getDurationMinutes() > 0) {
            DailyLogModel dailyLog = dailyLogDao.findById(walkLog.getDailyLogId());
            if (dailyLog != null) {
                // (선택) 엄밀히 하려면 dailyLog.getUserId() == userId 확인
                int current = dailyLog.getTotalWalkMinutes();
                int newTotal = Math.max(0, current - walkLog.getDurationMinutes());
                dailyLog.setTotalWalkMinutes(newTotal);
                dailyLogDao.update(dailyLog);
            }
        }

        walkLogDao.delete(walkLogId);
    }

    @Override
    public int getDailyTotalMinutes(Long userId, Long dailyLogId) {
        if (userId == null)
            throw new IllegalArgumentException("USER_ID_REQUIRED");
        if (dailyLogId == null)
            throw new IllegalArgumentException("DAILY_LOG_ID_REQUIRED");

        DailyLogModel dailyLog = dailyLogDao.findById(dailyLogId);
        if (dailyLog == null)
            throw new IllegalArgumentException("DAILY_LOG_NOT_FOUND");
        if (!userId.equals(dailyLog.getUserId()))
            throw new IllegalArgumentException("DAILY_LOG_FORBIDDEN");

        return dailyLog.getTotalWalkMinutes();
    }
}
