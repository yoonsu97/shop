package com.furniture.shop.global.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.session.HttpSessionEventPublisher;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
                .authorizeHttpRequests(auth -> auth
//                        .requestMatchers("/",
//                                "/login",
//                                "/h2-console/**",
//                                "/swagger-ui/**", "/v3/api-docs/**"
//                        ).permitAll()
                                .anyRequest().permitAll()
                        //.requestMatchers("/user/**").hasAnyRole("USER", "ADMIN")
                        //.requestMatchers("/admin/**").hasRole("ADMIN")
//                        .anyRequest().authenticated()
                )
                .formLogin(form -> form.disable())
//                .formLogin(form -> form
//                        .defaultSuccessUrl("/", true)
//                        .permitAll()
//                )
        ;
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService() { // 테스트 계정 설정하기.
        UserDetails user = User.builder()
                .username("user@naver.com")
                .password("{noop}1234")
                .roles("USER")
                .build();

        UserDetails user2 = User.builder()
                .username("user2@naver.com")
                .password("{noop}1234")
                .roles("USER")
                .build();

        UserDetails admin = User.builder()
                .username("admin@test.com")
                .password("{noop}1234")
                .roles("ADMIN")
                .build();

        return new InMemoryUserDetailsManager(user, admin, user2);
    }
}