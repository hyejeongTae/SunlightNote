package com.sunlightnote.global.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * SecurityContextHolder 에서 인증된 사용자 정보 조회
 */
public class SecurityUtil {

    public static Long GetCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return null;

        Object p = auth.getPrincipal();

        if (p instanceof Long) return (Long) p; // JWT 요청
        if (p instanceof CustomUserDetails) return ((CustomUserDetails) p).getUser().getId(); // 로그인 직후 등
        return null;
    }
}
