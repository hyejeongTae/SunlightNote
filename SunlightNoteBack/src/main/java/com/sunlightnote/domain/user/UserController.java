package com.sunlightnote.domain.user;

import com.sunlightnote.global.jwt.JwtUtil;
import com.sunlightnote.global.security.SecurityUtil;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService, JwtUtil jwtUtil) {
        this.userService = userService;
    }

    // 회원가입
    @PostMapping("/signup")
    public ResponseEntity<?> register(@RequestBody UserDto user) {
        UserDto result = userService.registUser(user);
        return new ResponseEntity<UserDto>(result, HttpStatus.CREATED);
    }

    // 내 정보 조회
    @GetMapping("/me")
    public ResponseEntity<?> getProfile() {
        Long userId = SecurityUtil.GetCurrentUserId();
        if (userId == null) {
            return ResponseEntity.status(401).build();
        }
        UserDto result = userService.getProfile(userId);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .header(HttpHeaders.PRAGMA, "no-cache")
                .header(HttpHeaders.EXPIRES, "0")
                .body(result);
    }

    // 로그인
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody UserLoginRequestDto request) {
        try {
            UserLoginResponseDto result = userService.login(request.getEmail(), request.getPassword());
            return ResponseEntity.ok(result);

        } catch (RuntimeException e) {
            String msg = e.getMessage();

            // 비활성화 계정
            if ("ACCOUNT_DEACTIVATED".equals(msg)) {
                return ResponseEntity.status(HttpStatus.LOCKED) // 423
                        .body(Map.of("code", "ACCOUNT_DEACTIVATED", "message", "비활성화된 계정입니다."));
            }

            // 비밀번호 불일치
            if ("BAD_CREDENTIALS".equals(msg)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED) // 401
                        .body(Map.of("code", "BAD_CREDENTIALS", "message", "이메일 또는 비밀번호가 올바르지 않습니다."));
            }

            // 계정 없음 (서비스에서 실제로 던질 때만)
            if ("USER_NOT_FOUND".equals(msg)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND) // 404
                        .body(Map.of("code", "USER_NOT_FOUND", "message", "해당 이메일의 계정을 찾을 수 없습니다."));
            }

            // 기타
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("code", "AUTH_FAILED", "message", "로그인에 실패했습니다."));
        }
    }

    // 회원정보 수정
    @PutMapping("/update")
    public ResponseEntity<?> updateProfile(@RequestBody UserDto user) {
        Long userId = SecurityUtil.GetCurrentUserId();
        userService.updateProfile(userId, user);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    // 비밀번호 변경 - 비밀번호 찾기 등에서 필요
    @PutMapping("/password")
    public ResponseEntity<?> changePassword(@RequestBody Map<String, String> passwords) {
        Long userId = SecurityUtil.GetCurrentUserId();
        userService.updatePassword(userId, passwords.get("oldPassword"), passwords.get("newPassword"));
        return new ResponseEntity<>(HttpStatus.OK);
    }

    // 회원 비활성화
    @PutMapping("/deactivate")
    public ResponseEntity<?> deactivate(@RequestBody Map<String, String> passwords) {
        Long userId = SecurityUtil.GetCurrentUserId();
        userService.deactivateUser(userId, passwords.get("password"));
        return new ResponseEntity<>(HttpStatus.OK);
    }

    // 회원 활성화
    @PutMapping("/activate")
    public ResponseEntity<?> activate(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        String password = body.get("password");

        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("code", "INVALID_REQUEST", "message", "email과 password는 필수입니다."));
        }

        userService.activateUser(email, password);
        return ResponseEntity.ok().build();
    }
}