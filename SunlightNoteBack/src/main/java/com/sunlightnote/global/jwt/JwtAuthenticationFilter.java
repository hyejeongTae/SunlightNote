package com.sunlightnote.global.jwt;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String HEADER_AUTH = "Authorization";

    private final JwtUtil jwtUtil;

    public JwtAuthenticationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        String path = request.getRequestURI();
        // 로그인, 회원가입 API는 필터링하지 않음
        if (path.startsWith("/api/user/login") || path.startsWith("/api/user/signup") || path.startsWith("/oauth/")) {
            return true;
        }
        return false;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        System.out.println("[JwtFilter] " + request.getRequestURI());

        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            filterChain.doFilter(request, response);
            System.out.println("if?");
            return;
        }
        // 디버그: Authorization 헤더, 쿠키, resolve된 토큰 값 출력 (임시)
        String authHeader = request.getHeader("Authorization");
        System.out.println("[JwtFilter] Authorization header=" + (authHeader == null ? "null" : authHeader));
        Cookie[] debugCookies = request.getCookies();
        if (debugCookies == null) {
            System.out.println("[JwtFilter] cookies=null");
        } else {
            for (Cookie dc : debugCookies) {
                System.out.println("[JwtFilter] cookie " + dc.getName() + "=" + dc.getValue());
            }
        }

        String token = resolveToken(request);
        System.out.println("[JwtFilter] resolved token=" + (token == null ? "null" : token));

        // 토큰 없으면 그냥 다음 필터로 (인증은 Security 설정이 판단)
        if (token == null || token.isBlank()) {
            filterChain.doFilter(request, response);
            return;
        }
        if (token != null && jwtUtil.validateToken(token) != null) {
            System.out.println("success to validate token");
            try {
                Long userId = jwtUtil.getUserId(token);

                Authentication authentication = new UsernamePasswordAuthenticationToken(
                        userId,
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_USER"))
                // 기본 권한 설정(프로젝트 내 관리자와 사용자 간에 구분이 없더라도 security에게 해당 대상이 유저임을 명시하기 위한 기본적인 작업
                // 필요)
                );
                SecurityContextHolder.getContext().setAuthentication(authentication);

            } catch (JwtException | IllegalArgumentException e) {
                System.out.println("or here?");
                // 토큰이 만료/위조/파싱 실패면 "인증 없이" 통과
                SecurityContextHolder.clearContext();
            }
        }
        filterChain.doFilter(request, response);
        System.out.println("jwt finished");
    }
    private String resolveToken(HttpServletRequest request) {
        // 1) Authorization 헤더 우선
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);
        }

        // 2) 없으면 쿠키에서 access_token 찾기
        Cookie[] cookies = request.getCookies();
        if (cookies == null) return null;

        for (Cookie c : cookies) {
            if ("access_token".equals(c.getName())) {
                return c.getValue();
            }
        }
        return null;
    }
}
