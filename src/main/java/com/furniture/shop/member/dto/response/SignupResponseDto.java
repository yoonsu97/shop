package com.furniture.shop.member.dto.response;

import com.furniture.shop.member.entity.Member;
import lombok.Getter;

@Getter
public class SignupResponseDto {

    private Long id;
    // private String username;
    private String email;
    //private String nickname;
    //private String name;

    public SignupResponseDto(Member member) {
        this.id = member.getId();
        // this.username = member.getUsername();
        this.email = member.getEmail(); // 가입된 이메일 확인
        //this.nickname = member.getNickname(); // 닉네임 표시
        //this.name = member.getName(); // 사용자 이름 확인
    }

    /**
     * ➤ 회원가입 응답 DTO(SignupResponseDto)는 본질적으로 "회원 생성 결과"만 전달
     *
     * 닉네임/이름은 “마이페이지 조회(MemberResponseDto)”에서 내려주는 게 일반적.
     */
}
