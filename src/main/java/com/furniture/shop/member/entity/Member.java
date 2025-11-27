package com.furniture.shop.member.entity;

import com.furniture.shop.global.common.entity.BaseTimeEntity;
import com.furniture.shop.global.common.entity.SoftDeleteEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
@Table(
        name = "members",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_member_username", columnNames = "username"),
                @UniqueConstraint(name = "uk_member_email", columnNames = "email"),
                @UniqueConstraint(name = "uk_member_phone", columnNames = "phone")
        }
        )
public class Member extends SoftDeleteEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;  // 회원 PK

    @Column(nullable = false, unique = true, length = 50)
    private String username;  // 로그인 ID

    @Column(unique = true, length = 50)
    private String nickname;  // 닉네임

    @Column(nullable = false, length = 255)
    private String password;  // 암호화 비밀번호

    @Column(nullable = false, length = 100)
    private String name;  // 실명

    @Column(nullable = false, unique = true, length = 255)
    private String email;  // 이메일

    @Column(nullable = false, unique = true, length = 20)
    private String phone;  // 전화번호

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private MemberGrade grade = MemberGrade.BRONZE;  // 회원 등급

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private MemberRole role = MemberRole.ROLE_USER;  // 권한

    // 회원 탈퇴
    public void softDelete() {
        this.markAsDeleted();
    }

    // 복구
    public void restoreMember() {
        restore();
    }
}
