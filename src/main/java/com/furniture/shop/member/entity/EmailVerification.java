package com.furniture.shop.member.entity;

import com.furniture.shop.global.common.entity.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
@Entity
@Table(name = "email_verifications",
        uniqueConstraints = {
            @UniqueConstraint(name = "uk_email_purpose",
                                columnNames = {"email", "purpose"}
            )
    }
) // 이메일 인증코드 최신만 남게 하기 위함. 인덱스
public class EmailVerification extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // NULL 허용 (비회원 인증 가능)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id")
    private Member member;

    @Column(nullable = false, length = 255)
    private String email;

    @Column(nullable = false, length = 20)
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EmailPurpose purpose; // SIGNUP / RESET_PASSWORD / CHANGE_EMAIL

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private EmailStatus status = EmailStatus.PENDING;

    @Column(nullable = false)
    private LocalDateTime expiresAt; // 인증코드 만료 시각

    @Column(nullable = true)
    private LocalDateTime verifiedAt; // 인증 성공 시각

    @Builder.Default
    @Column(nullable = false)
    private int attemptCount = 0;

    @Column(nullable = true)
    private LocalDate attemptResetDate;
}
