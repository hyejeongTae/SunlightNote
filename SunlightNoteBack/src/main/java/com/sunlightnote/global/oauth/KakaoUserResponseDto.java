package com.sunlightnote.global.oauth;

import com.fasterxml.jackson.annotation.JsonProperty;

public record KakaoUserResponseDto(
        Long id,
        @JsonProperty("kakao_account") KakaoAccount kakaoAccount
) {
    public record KakaoAccount(Profile profile){
        public record Profile(String nickname){}
    }
}
