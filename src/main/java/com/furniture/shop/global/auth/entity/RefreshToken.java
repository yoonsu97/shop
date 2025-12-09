/*
package com.furniture.shop.global.auth.entity;

import com.furniture.shop.global.common.entity.BaseTimeEntity;
import com.furniture.shop.member.entity.Member;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // JPA만 알아서 하도록 안전장치. 개발자에게는 닫아두는 기본생성자를 만들기 위함.
@AllArgsConstructor
@Builder
@Entity
@Table(
        name = "refresh_tokens",
        indexes = {
                @Index(name = "idx_member", columnList = "member_id"),
                @Index(name = "idx_expiresAt", columnList = "expiresAt") // 토큰 만료 스케쥴 삭제용
        }
)
public class RefreshToken extends BaseTimeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 어떤 회원 토큰인지
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id")
    private Member member;

    @Column(nullable = false, length = 255)
    private String refreshTokenHash; // Refresh Token을 해싱한 값 (DB에 원본 저장 금지)

    @Column(length = 255)
    private String deviceInfo; // 로그인한 기기 정보(브라우저/OS 등)

    @Column(length = 45)
    private String ipAddress; // 로그인 시 사용한 IP 주소

    @Column(nullable = false)
    @Builder.Default
    private boolean revoked = false; // 토큰 폐기 여부(해킹/탈취 시 즉시 무효 처리)

    private LocalDateTime revokeAt; // 토큰 초기화(폐기) 시간

    @Column(nullable = false)
    private LocalDateTime expiresAt; // 토큰 만료 시간
}
*/
