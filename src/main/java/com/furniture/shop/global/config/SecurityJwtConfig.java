//package com.furniture.shop.global.config;
//
//import com.furniture.shop.global.auth.jwt.JwtAuthenticationFilter;
//import lombok.RequiredArgsConstructor;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
//import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
//import org.springframework.security.config.http.SessionCreationPolicy;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.security.web.SecurityFilterChain;
//import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
//import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
//
//@Configuration
//@EnableWebSecurity
//@RequiredArgsConstructor
//public class SecurityJwtConfig {
//
//    private final JwtAuthenticationFilter jwtAuthenticationFilter;
//
//    @Bean
//    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
//
//        http
//                // 🔹 세션 + csrf 비활성화 → JWT 사용하려면 필수
//                .csrf(AbstractHttpConfigurer::disable)
//                .sessionManagement(session ->
//                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
//
//                // 🔹 경로별 인증 설정
//                .authorizeHttpRequests(auth -> auth
//                        .requestMatchers(
//                                "/",
//                                "/members/login",
//                                "/members/signup",
//                                "/api/members/login",
//                                "/api/members/signup",
//                                "/css/**",
//                                "/js/**",
//                                "/images/**",
//                                "/favicon.ico",
//                                "/h2-console/**",
//                                "/swagger-ui.html",
//                                "/swagger-ui/**",
//                                "/v3/api-docs/**"
//                        ).permitAll()
//                        // 🔐 관리자만
//                        .requestMatchers("/admin/**", "/api/admin/**").hasRole("ADMIN")
//                        // 🔐 나머지 /api/** 는 로그인된 사용자면 통과
//                        .requestMatchers("/api/**").authenticated()
//                        // 그 외에도 일단 로그인 필요하게
//                        .anyRequest().permitAll()
//                )
//
//                // 🔹 시큐리티 내장 로그인/로그아웃 기능 비활성화 (JWT만 사용)
//                .formLogin(AbstractHttpConfigurer::disable)
//                .httpBasic(AbstractHttpConfigurer::disable)
//                .logout(AbstractHttpConfigurer::disable)
//
//                // 🔹 JWT 필터 등록
//                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
//
//        http.headers(headers -> headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin));
//
//        return http.build();
//    }
//    @Bean
//    public PasswordEncoder passwordEncoder() {
//        return new BCryptPasswordEncoder();
//    }
//}
