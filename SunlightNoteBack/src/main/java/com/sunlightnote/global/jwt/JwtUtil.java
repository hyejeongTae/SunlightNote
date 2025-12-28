package com.sunlightnote.global.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {
    private String key = "sunlightnotewithsujeonganshaejeong20251226";
    private SecretKey secretKey = Keys.hmacShaKeyFor(key.getBytes(StandardCharsets.UTF_8));

    public String createToken(Long userId) {
        Date exp = new Date(System.currentTimeMillis() + (1000 * 60 * 60 * 24)); // 24시간
        return Jwts.builder().header().add("typ", "JWT").and()
                .subject(String.valueOf(userId))
                .expiration(exp)
                .signWith(secretKey).compact();
    }

    /**
     * 유효성 검사
     */
    public Jws<Claims> validateToken(String token) {
        return Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token);
    }

    /**
     * 토큰에서 userId 가져오기
     * 페이로드에서 subject 값 추출
     */
    public Long getUserId(String token) {
        return Long.parseLong(validateToken(token).getPayload().getSubject());
    }
}
