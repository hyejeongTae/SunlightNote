package com.sunlightnote.domain.usercharacter;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserCharacterServiceImpl implements UserCharacterService {

    private final UserCharacterDao userCharacterDao;

    public UserCharacterServiceImpl(UserCharacterDao userCharacterDao) {
        this.userCharacterDao = userCharacterDao;
    }

    // 1. 유저 캐릭터 전체 조회
    @Override
    public List<UserCharacterResponseDto> getAllUserCharacters(Long userId) {
        return userCharacterDao.selectAllUserCharacters(userId);
    }

    // 2. 단일 유저 캐릭터 상세 조회
    @Override
    public UserCharacterResponseDto getUserCharacter(Long userId, Long characterId) {
        return userCharacterDao.selectUserCharacter(userId, characterId);
    }

    // 3. 대표 캐릭터 조회
    @Override
    public UserCharacterResponseDto getMainCharacter(Long userId) {
        return userCharacterDao.selectMainCharacter(userId);
    }

    // 4. 대표 캐릭터 설정
    @Override
    @Transactional
    public void setMainCharacter(Long userId, Long characterId) {
        // 1. 기존 대표 캐릭터 해제
        // 1.1 기존 대표 캐릭터 조회 후 캐릭터 아이디 가져오기 (없을 경우 그냥 진행)
        UserCharacterResponseDto existingMainCharacter = userCharacterDao.selectMainCharacter(userId);
        if (existingMainCharacter != null) {
            Long unsetTarget = existingMainCharacter.getCharacterId();
            // 1.2 기존 대표 캐릭터가 있으면 해제 1반환시 제대로 작동
            int result1 = userCharacterDao.updateUnsetMainCharacter(userId, unsetTarget);
        }
        // 2. 새로운 대표 캐릭터 설정
        int result2 = userCharacterDao.updateSetMainCharacter(userId, characterId);

        // TODO: 예외처리 둘 중에 하나라도 1이 아닌 경우,
    }
}
