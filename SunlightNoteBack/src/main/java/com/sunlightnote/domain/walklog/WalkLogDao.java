package com.sunlightnote.domain.walklog;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface WalkLogDao {

    WalkLogModel selectByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    /** 저장 */
    int insert(WalkLogModel walkLog);

    /** 수정 */
    int update(WalkLogModel walkLog);

    /** 삭제 */
    int delete(@Param("id") Long id);

    /** 특정 DailyLog에 속한 산책 기록 일괄 삭제 */
    int deleteByDailyLogId(@Param("dailyLogId") Long dailyLogId);

    /** ID 조회 */
    WalkLogModel selectById(@Param("id") Long id);

    /** DailyLog별 조회 */
    List<WalkLogModel> selectByDailyLogId(@Param("dailyLogId") Long dailyLogId);

}
