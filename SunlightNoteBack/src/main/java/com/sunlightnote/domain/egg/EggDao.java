package com.sunlightnote.domain.egg;

import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface EggDao {
    // 내 알 조회
    public EggModel selectMyEgg(Long userId);

    // 알 지급 처리 - insert
    public int insertEgg(EggModel eggModel);

    // 알 부화 처리
    public void updateEggStatus(EggModel eggModel);

    // 각 타입별 egg 테이블에 있는 아이디 가져오기
    public Long selectEggIdByType(String type);
}
