package com.furniture.shop.member.entity;

import com.furniture.shop.global.common.entity.SoftDeleteEntity;
import com.furniture.shop.global.common.exception.CustomException;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import static com.furniture.shop.global.common.exception.ErrorCode.INVALID_PASSWORD;
import static com.furniture.shop.global.common.exception.ErrorCode.SAME_PASSWORD;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
@Table(
        name = "members",
        uniqueConstraints = { // 이메일 로그인으로 변경
                // @UniqueConstraint(name = "uk_member_username", columnNames = "username"),
                @UniqueConstraint(name = "uk_member_email", columnNames = "email"),
                @UniqueConstraint(name = "uk_member_phone", columnNames = "phone"),
                @UniqueConstraint(name = "uk_member_nickname", columnNames = "nickname")
        },
        indexes = {
                @Index(name = "idx_member_name", columnList = "name"),
                @Index(name = "idx_member_email", columnList = "email")
        }
)
public class Member extends SoftDeleteEntity {
    // Serializable 메모리저장 = db저장

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // 회원 PK

    // @Column(nullable = true, unique = true, length = 50)
    // private String username; // 로그인 ID // 이메일 로그인으로 변경 주석처리.

    @Column(nullable = false, unique = true, length = 50)
    private String nickname; // 닉네임

    @Column(nullable = false, length = 255)
    private String password; // 암호화 비밀번호

    @Column(nullable = false, length = 100)
    private String name; // 실명

    @Column(nullable = false, unique = true, length = 255)
    private String email; // 로그인 , 이메일

    @Column(nullable = false, unique = true, length = 20)
    private String phone; // 전화번호

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private MemberGrade grade = MemberGrade.BRONZE; // 회원 등급

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private MemberRole role = MemberRole.ROLE_USER; // 권한

    public void updateGrade(MemberGrade grade) {
        this.grade = grade;
    }

    public void updateNickname(String nickname) { // 닉네임 변경
        this.nickname = nickname;
    }

    public void updatePhone(String phone) { // 전화번호 변경
        this.phone = phone;
    }

    // 기존 기능 (외부에서 인코딩 해서 넣을 때)
    public void updatePassword(String password) { // 비밀번호 변경 (인코딩 된 값만 전달)
        this.password = password;
    }
    // ✔ 도메인 기반 비밀번호 변경 기능 (권장)
    public void changePassword(String currentPassword, String newPassword, PasswordEncoder encoder) {

        if (!encoder.matches(currentPassword, this.password)) {
            throw new CustomException(INVALID_PASSWORD);
        }

        if (encoder.matches(newPassword, this.password)) {
            throw new CustomException(SAME_PASSWORD);
        }

        this.password = encoder.encode(newPassword);
    }

    // 회원 탈퇴
    public void softDelete() {
        super.markAsDeleted();
    }

    // 복구
    public void restoreMember() {
        super.restore();
    }
}
