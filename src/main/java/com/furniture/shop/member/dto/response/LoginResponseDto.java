package com.furniture.shop.member.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Builder
public class LoginResponseDto { // 로그인 성공 시 JWT 토큰 반환 DTO
    private String accessToken;
    private String refreshToken;
}
