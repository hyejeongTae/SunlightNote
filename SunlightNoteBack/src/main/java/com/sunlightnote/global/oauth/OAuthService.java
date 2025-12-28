package com.sunlightnote.global.oauth;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

@Service
public class OAuthService {
    private final RestClient authClient;
    private final RestClient apiClient;
    private final KakaoOAuthProperties kakaoOAuthProperties;

    public OAuthService(@Qualifier("kakaoAuthClient") RestClient kakaoAuthClient, @Qualifier("kakaoApiClient") RestClient apiClient, KakaoOAuthProperties kakaoOAuthProperties) {
        this.authClient = kakaoAuthClient;
        this.apiClient = apiClient;
        this.kakaoOAuthProperties= kakaoOAuthProperties;
    }


    /**
     * kakao code -> access token 교환
     * @param code
     * @return
     */
    public KakaoTokenResponseDto exchangeCode(String code) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "authorization_code");
        form.add("client_id", kakaoOAuthProperties.clientId());
        form.add("redirect_uri", kakaoOAuthProperties.redirectUri());
        form.add("code", code);

        // client secret 사용 ON이면 포함
        if (kakaoOAuthProperties.clientSecret() != null && !kakaoOAuthProperties.clientSecret().isBlank()) {
            form.add("client_secret", kakaoOAuthProperties.clientSecret());
        }

        return authClient.post()
                .uri("/oauth/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(KakaoTokenResponseDto.class);
    }

    /** kakao access token -> 사용자 정보 조회
     * @param accessToken
     * @return
     */
    public KakaoUserResponseDto getUserInfo(String accessToken) {
        return apiClient.get()
                .uri("/v2/user/me")
                .header("Authorization", "Bearer " + accessToken)
                .retrieve()
                .body(KakaoUserResponseDto.class);
    }

    public String GetUserInfoRaw(String argAccessToken) {
        return apiClient.get()
                .uri("/v2/user/me")
                .header("Authorization", "Bearer " + argAccessToken)
                .retrieve()
                .body(String.class);
    }
}
