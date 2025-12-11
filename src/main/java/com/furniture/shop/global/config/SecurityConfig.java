package com.furniture.shop.global.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * ============================================================
     * 🔐 현재 적용된 인증 방식 : "세션 기반 인증 (FormLogin)"
     * - JSESSIONID 쿠키를 사용하여 로그인/인증 유지
     * - Spring Security가 세션 생성 및 관리
     * - CSRF는 비활성화 (필요하면 활성화 가능)
     *
     * 🚫 사용하지 않는 기능:
     * - JWT 인증 (AccessToken/RefreshToken)
     * - Redis 기반 RefreshToken 저장
     *
     * ✨ 아래 하단에 "JWT 전용 설정"을 주석으로 남겨둠
     *   → 다음 프로젝트에서 JWT를 다시 쓸 때 참고 가능
     * ============================================================
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable) // (필요하면 enable 가능)
                .headers(headers -> headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin))

                // 허용 경로 설정
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/",                 // 메인 페이지
                                "/auth/login",       // 로그인 페이지
                                "/auth/signup",      // 회원가입 페이지
                                "/products/**",      // 상품 상세
                                "/category/**",      // 카테고리 목록/상품
                                "/categories/**",
                                "/search/**",
                                "/auth/find-password",
                                "/auth/find-password/**",
                                "/auth/api/**",
                                "/css/**",
                                "/js/**",
                                "/images/**",
                                "/uploads/**",
                                "/favicon.ico",
                                "/h2-console/**",
                                "/payments/**"
                        ).permitAll()
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/cart/**", "/order/**", "/orders/**")
                        .authenticated()
                        .requestMatchers("/mypage/**").authenticated()
                        .anyRequest().authenticated()
                )
                /* 🔥 비회원 → 로그인 페이지 말고 메인으로 이동 */
//                .exceptionHandling(ex -> ex
//                        .authenticationEntryPoint((request, response, authException) -> {
//                            response.sendRedirect("/");   // 메인페이지로 이동
//                        })
//                )

                // 세션 기반 로그인(FormLogin)
                .formLogin(form -> form
                        .loginPage("/auth/login")          // GET 로그인 페이지
                        .loginProcessingUrl("/auth/login")   // POST 로그인 처리
                        .usernameParameter("email")
                        .passwordParameter("password")
                        .defaultSuccessUrl("/", true)
                        .failureUrl("/auth/login?error=true")
                        .permitAll()
                )

                // 로그아웃 설정
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/auth/login")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }


    /**
     * ============================================================
     * 🔥 JWT 전환 시 참고용 (현재는 사용하지 않음)
     *
     * ▼ 다음 옵션들을 사용하면 "JWT 토큰 기반 인증"으로 바뀜
     *
     * http
     *      .csrf(AbstractHttpConfigurer::disable)
     *      .sessionManagement(session ->
     *              session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
     *      )
     *      .formLogin(AbstractHttpConfigurer::disable)
     *      .httpBasic(AbstractHttpConfigurer::disable)
     *      .logout(AbstractHttpConfigurer::disable)
     *      .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
     *
     * 사용되는 클래스들:
     * - JwtProvider
     * - JwtAuthenticationFilter
     * - LoginResponseDto
     * - RefreshToken, RefreshTokenRepository
     * - RefreshTokenHashUtil
     *
     * ============================================================
     */
}
