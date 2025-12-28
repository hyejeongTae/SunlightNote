package com.sunlightnote.domain.usercharacter;

import com.sunlightnote.domain.character.CharacterDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface UserCharacterDao {
    // 내가 보유한 캐릭터의 아이디 타입별 조회
    public List<Long> selectMyCharacterUserIdByType(@Param("userId") Long userId, @Param("characterType") String type);

    // 내가 보유한 캐릭터 전체 조회 후 타입 항목 리스트 제공
    public List<String> selectMyCharacterTypeByUserId(Long userId);

    // 내 캐릭터 추가(알 부화에 따른)
    public int insertUserCharacter(UserCharacterModel userCharacterModel);

    // 제일 처음 캐릭터 추가(메인으로 지정)
    public int insertFirstUserCharacter(UserCharacterModel userCharacterModel);

    // 가장 최근에 설정한 내 메인 캐릭터 찾기
    public UserCharacterModel getUserCharacterId(Long userId);

    // 1. 유저 캐릭터 전체 조회
    public List<UserCharacterResponseDto> selectAllUserCharacters(Long userId);

    // 2. 단일 유저 캐릭터 상세 조회
    public UserCharacterResponseDto selectUserCharacter(@Param("userId") Long userId,
            @Param("characterId") Long characterId);

    // 3. 대표 캐릭터 조회
    public UserCharacterResponseDto selectMainCharacter(Long userId);

    // 4. 대표 캐릭터 설정
    // 4-1. 기존 대표 캐릭터 해제
    public int updateUnsetMainCharacter(@Param("userId") Long userId, @Param("characterId") Long characterId);

    // 4-2. 새로운 대표 캐릭터 설정
    public int updateSetMainCharacter(@Param("userId") Long userId, @Param("characterId") Long characterId);

}
