package com.sunlightnote.global.oauth;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class KakaoClientConfig {
    @Bean
    public RestClient kakaoAuthClient(RestClient.Builder b){
        return b.baseUrl("https://kauth.kakao.com").build();
    }

    @Bean
    public RestClient kakaoApiClient(RestClient.Builder b){
        return b.baseUrl("https://kapi.kakao.com").build();
    }
}
