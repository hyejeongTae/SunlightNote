package com.sunlightnote.domain.user;

public record UserLoginResponseDto (
    Long userId,
    String email,
    String nickname,
    String accessToken
){}