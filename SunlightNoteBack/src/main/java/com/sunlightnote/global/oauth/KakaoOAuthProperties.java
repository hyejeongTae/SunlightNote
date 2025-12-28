package com.sunlightnote.global.oauth;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix="kakao")
public record KakaoOAuthProperties(String clientId,
                                   String redirectUri,
                                   String clientSecret) {
}
