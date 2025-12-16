package com.furniture.shop.member.dto.response;

import com.furniture.shop.member.entity.Member;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class MemberResponseDto {

    private Long id;
    // private String username;
    private String name;
    private String nickname;
    private String email;
    private String phone;
    private String grade;
    private String role;
    private LocalDateTime createdAt;
    private LocalDateTime deletedAt;

    public MemberResponseDto(Member member) {
        this.id = member.getId();
        // this.username = member.getUsername();
        this.name = member.getName();
        this.nickname = member.getNickname();
        this.email = member.getEmail();
        this.phone = member.getPhone();
        this.grade = member.getGrade().name();
        this.role = member.getRole().name();
        this.createdAt = member.getCreatedAt();
        this.deletedAt = member.getDeletedAt();

    }
}
