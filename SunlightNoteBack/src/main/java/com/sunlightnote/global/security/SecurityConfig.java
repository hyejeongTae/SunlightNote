package com.sunlightnote.global.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sunlightnote.global.jwt.JwtAuthenticationFilter;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Spring Security 설정 클래스
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final CustomUserDetailsService customUserDetailsService;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(CustomUserDetailsService customUserDetailsService,
            JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.customUserDetailsService = customUserDetailsService;
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    /**
     * Security 관련 비밀번호 암호화 Bean 설정
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * 로그인할 때 사용자를 찾고 비민번호를 비교할지에 관한 길잡이
     */
    @Bean
    public AuthenticationManager authenticationManager(HttpSecurity http, PasswordEncoder passwordEncoder)
            throws Exception {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(customUserDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(provider);
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/user/signup", "/api/user/login", "/api/user/activate", "/api/oauth/**",
                                "/uploads/**")
                        .permitAll()
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll() // swagger-ui
                                                                                                              // 허용
                        .anyRequest().authenticated() // 나머지 요청은 인증 필요
                )
                .userDetailsService(customUserDetailsService)
                /*
                 * security 기반일 때는 session 사용
                 * jwt 기반일 때는 session 사용 안함
                 *
                 * .formLogin(login -> login
                 * .loginProcessingUrl("/login")
                 * .successHandler((request, response, authentication) -> {
                 * // 로그인 성공 시 처리 로직
                 * response.setStatus(HttpServletResponse.SC_OK);
                 * response.setContentType("application/json;charset=UTF-8");
                 * 
                 * var body = Map.of(
                 * "username", authentication.getName()
                 * );
                 * ObjectMapper mapper = new ObjectMapper();
                 * mapper.writeValue(response.getWriter(), body);
                 * })
                 * .failureHandler((request, response, exception) -> {
                 * // 로그인 실패 시 처리 로직
                 * response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                 * })
                 * .permitAll()
                 * )
                 */

                /*
                 * .logout(logout -> logout
                 * .logoutUrl("/logout")
                 * .logoutSuccessHandler((request, response, authentication) -> {
                 * response.setStatus(HttpServletResponse.SC_OK);
                 * })
                 * .invalidateHttpSession(true)
                 * .deleteCookies("JSESSIONID")
                 * .permitAll()
                 * )
                 */
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    private CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(
                //"http://localhost:3000",
                //"http://localhost:8080",
                "https://sunlightnote.site"));

        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));

        config.setAllowedHeaders(List.of("*"));

        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", config);

        return source;
    }

}
