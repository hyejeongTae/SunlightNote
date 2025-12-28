package com.sunlightnote.domain.usercharacter;

import com.sunlightnote.global.security.SecurityUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user-characters")
public class UserCharacterController {

    private final UserCharacterService userCharacterService;

    public UserCharacterController(UserCharacterService userCharacterService) {
        this.userCharacterService = userCharacterService;
    }

    //1. 유저 캐릭터 전체 조회 -> 내가 가진 리스트 대상을 character 테이블과 join해 정보를 다 가져오기
    @GetMapping
    public ResponseEntity<?> getAllUserCharacters() {
        Long userId= SecurityUtil.GetCurrentUserId();
        List<UserCharacterResponseDto> userCharacters = userCharacterService.getAllUserCharacters(userId);
        return ResponseEntity.ok(userCharacters);
    }

    //2. 단일 유저 캐릭터 조회 -> 대상을 character 테이블과 join해 정보를 다 가져오기
    @GetMapping("/{characterId}")
    public ResponseEntity<?> getUserCharacter( @PathVariable Long characterId) {
        Long userId= SecurityUtil.GetCurrentUserId();
        UserCharacterResponseDto userCharacter = userCharacterService.getUserCharacter(userId, characterId);
        return ResponseEntity.ok(userCharacter);
    }

    //3. 대표 캐릭터 조회 -> 이미지 포함 단일 개체 상세 조회
    @GetMapping("/main")
    public ResponseEntity<?> getMainCharacter() {
        Long userId= SecurityUtil.GetCurrentUserId();
        UserCharacterResponseDto mainCharacter = userCharacterService.getMainCharacter(userId);
        return ResponseEntity.ok(mainCharacter);
    }

    //4. 대표 캐릭터 설정
    @PostMapping("/main")
    public ResponseEntity<Void> setMainCharacter(@RequestParam Long characterId) {
        Long userId= SecurityUtil.GetCurrentUserId();
        userCharacterService.setMainCharacter(userId, characterId);
        return new ResponseEntity<>(HttpStatus.CREATED);
    }
}
