package com.sunlightnote.global.oauth;

import com.sunlightnote.domain.user.UserService;
import com.sunlightnote.global.jwt.JwtUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.security.SecureRandom;
import java.util.Base64;

@RestController
@RequestMapping("/api/oauth")
public class OAuthController {

    private static final String KAKAO_STATE = "KAKAO_OAUTH_STATE";
    private static final String USED_CODE_PREFIX = "KAKAO_USED_CODE_";
    private final OAuthService oAuthService;
    private final UserService userService;
    private final JwtUtil jwtUtil;
    private final KakaoOAuthProperties kakaoOAuthProperties;
    private final SecureRandom rng = new SecureRandom();

    public OAuthController(KakaoOAuthProperties kakaoOAuthProperties, OAuthService oAuthService, UserService userService, JwtUtil jwtUtil) {
        this.kakaoOAuthProperties = kakaoOAuthProperties;
        this.oAuthService = oAuthService;
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }

    @GetMapping("/kakao/login")
    public ResponseEntity<Void> KakaoLogin(HttpSession argSession) {
        // 1) state 생성 + 세션 저장 (CSRF 방어)
        String state = GenerateState();
        argSession.setAttribute(KAKAO_STATE, state);

        // 2) 카카오 authorize URL 생성
        String redirectUrl = UriComponentsBuilder
                .fromHttpUrl("https://kauth.kakao.com/oauth/authorize")
                .queryParam("response_type", "code")
                .queryParam("client_id", kakaoOAuthProperties.clientId())
                .queryParam("redirect_uri", kakaoOAuthProperties.redirectUri())
                .queryParam("state", state) // 권장 :contentReference[oaicite:3]{index=3}
                .build(true)
                .toUriString();

        System.out.println("KAKAO AUTH URL = " + redirectUrl);

        // 3) 302 리다이렉트
        return ResponseEntity.status(302)
                .header(HttpHeaders.LOCATION, redirectUrl)
                .build();
    }

    private String GenerateState() {
        byte[] bytes = new byte[24];
        rng.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    @GetMapping("/kakao/callback")
    public ResponseEntity<?> KakaoCallback(@RequestParam(required = false) String code,
                                                @RequestParam(required = false) String state,
                                                @RequestParam(required = false) String error,
                                                @RequestParam(required = false, name = "error_description") String errorDescription,
                                                HttpSession argSession) {

        if (error != null) {
            return ResponseEntity.badRequest().body("Kakao login failed: " + error + " / " + errorDescription);
        }
        if (code == null || state == null) {
            return ResponseEntity.badRequest().body("Missing code/state");
        }

        //state 검증 - 내가 login에서 저장한 state와 같아야 함
        String savedState = (String) argSession.getAttribute(KAKAO_STATE);
        if (savedState == null || !savedState.equals(state)) {
            return ResponseEntity.status(401).body("Invalid state");
        }

        // 여기까지가 code 발급 완료 단계
        // 다음 단계: code를 토큰으로 교환(POST /oauth/token) :contentReference[oaicite:6]{index=6}

        //state 즉시 제거
        argSession.removeAttribute(KAKAO_STATE);

        //code 1회 사용보장
        String usedCodeKey = USED_CODE_PREFIX + code;
        if(argSession.getAttribute(usedCodeKey) != null) {
            return ResponseEntity.badRequest().body("Code already used");
        }
        argSession.setAttribute(usedCodeKey, true);

        //코드를 기반으로 토큰 생성
        KakaoTokenResponseDto token = oAuthService.exchangeCode(code);
        KakaoUserResponseDto userInfo = oAuthService.getUserInfo(token.accessToken());
        Long kakaoId = userInfo.id();
        System.out.println("[KAKAO] kakaoId = " + kakaoId);

        String raw = oAuthService.GetUserInfoRaw(token.accessToken());
        System.out.println("KAKAO RAW JSON = " + raw);

        String nickname = (userInfo.kakaoAccount() != null && userInfo.kakaoAccount().profile() != null)
                ? userInfo.kakaoAccount().profile().nickname()
                : null;
        System.out.println(nickname);
        Long userId = userService.upsertKakaoUser(kakaoId, nickname);

        String jwt = jwtUtil.createToken(userId);
        System.out.println(jwt);
        ResponseCookie cookie = ResponseCookie.from("access_token", jwt)
                .httpOnly(true)
            .secure(true)          // 운영환경에서는 true로 유지 (HTTPS 필요)
            .path("/")
            .sameSite("None")        // 외부 OAuth 리다이렉트에서 쿠키가 수락되도록 None으로 설정
                .maxAge(60 * 60 * 24)   // 1일 등 원하는 값
                .build();

        return ResponseEntity.status(302)
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .header(HttpHeaders.LOCATION, "https://sunlightnote.site/") // 프론트 홈
                .build();
    }

}
