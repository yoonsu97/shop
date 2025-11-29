package com.furniture.shop.member.dto.response;

import com.furniture.shop.member.entity.Member;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Builder
public class LoginResponseDto { // 로그인 성공 시 JWT 토큰 반환 DTO
    //private String accessToken;
    //private String refreshToken;

    private Long id;
    private String email;
    private String nickname;
    private String name;

    public LoginResponseDto(Member member) {
        this.id = member.getId();
        this.email = member.getEmail();
        this.nickname = member.getNickname();
        this.name = member.getName();
    }
}
