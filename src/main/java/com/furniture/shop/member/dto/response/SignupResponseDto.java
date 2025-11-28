package com.furniture.shop.member.dto.response;

import com.furniture.shop.member.entity.Member;
import lombok.Getter;

@Getter
public class SignupResponseDto {

    private Long id;
    // private String username;
    private String email;
    private String nickname;
    private String name;

    public SignupResponseDto(Member member) {
        this.id = member.getId();
        // this.username = member.getUsername();
        this.email = member.getEmail(); // 가입된 이메일 확인
        this.nickname = member.getNickname(); // 닉네임 표시
        this.name = member.getName(); // 사용자 이름 확인
    }
}
