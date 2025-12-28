package com.sunlightnote.domain.user;

import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserDao {
	//회원가입
	public void insertUser(UserDto user);

	//이메일 중복 확인
	public int emailDoubleCheck(String email);

    //내 정보 조회
    public UserModel selectUserById(Long id);

    //로그인
    public UserModel findByEmail(String email);

    //회원정보 수정
    public void updateUser(UserDto user);

    //비밀번호 변경
    public void updatePassword(Long id, String oldPassword, String newPassword);

    //회원 비활성화
    public void deactivateProfile(UserModel user);

    //회원 활성화
    public void activateProfile(UserModel user);

    //kakao
    UserModel selectByKakaoId(Long kakaoId);

    void insertKakaoUser(UserModel user);

}
