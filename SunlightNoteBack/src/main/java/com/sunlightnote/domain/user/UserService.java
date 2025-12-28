package com.sunlightnote.domain.user;

public interface UserService {
    // 회원가입
    public UserDto registUser(UserDto user);

    // 이메일 중복 확인
    public void checkEmail(String email);

    // 내 정보 조회
    public UserDto getProfile(Long id);

    // 로그인 - JWT 토큰 발급
    public UserLoginResponseDto login(String email, String password);

    // 회원정보 수정
    public void updateProfile(Long id, UserDto user);

    // 비밀번호 변경
    public void updatePassword(Long id, String oldPassword, String newPassword);

    // 회원 비활성화
    public void deactivateUser(Long id, String password);

    // 회원 활성화
    public void activateUser(String email, String password);

    // kakao 아이디 없으면 만들고, 있으면 가져오도록
    public Long upsertKakaoUser(Long kakaoId, String nickname);
}
