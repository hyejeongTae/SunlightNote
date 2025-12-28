package com.sunlightnote.domain.character;

import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface CharacterDao {
    //id로 단일 캐릭터 조회
    public CharacterModel selectCharacterById(Long id);

    //타입별 캐릭터의 아이디를 조회 EggServiceImpl의 부화 시 사용
    public List<Long> selectCharacterIdByType(String type);
}
