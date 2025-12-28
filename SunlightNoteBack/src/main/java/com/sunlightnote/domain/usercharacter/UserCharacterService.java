package com.sunlightnote.domain.usercharacter;

import com.sunlightnote.domain.character.CharacterDto;

import java.util.List;

public interface UserCharacterService {
    //1. 유저 캐릭터 전체 조회
    public List<UserCharacterResponseDto> getAllUserCharacters(Long userId);

    //2. 단일 유저 캐릭터 조회
    public UserCharacterResponseDto getUserCharacter(Long userId, Long characterId);

    //3. 대표 캐릭터 조회
    public UserCharacterResponseDto getMainCharacter(Long userId);

    //4. 대표 캐릭터 설정
    public void setMainCharacter(Long userId, Long characterId);

}
