package com.furniture.shop.coupon.entity;

import com.furniture.shop.global.common.entity.BaseTimeEntity;
import com.furniture.shop.member.entity.Member;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CouponIssue extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "coupon_id", nullable = false)
    private Coupon coupon;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CouponIssueStatus status = CouponIssueStatus.ISSUED;

    @Column(nullable = false)
    private LocalDateTime issuedAt;  // 발급일

    private LocalDateTime usedAt;

    private LocalDateTime expiredAt;

  //-----------------------------------//
    //상태 변경 메서드
    public void markAsUsed() {
        this.status = CouponIssueStatus.USED;
        this.usedAt = LocalDateTime.now();
    }

    public void markAsExpired() {
        this.status = CouponIssueStatus.EXPIRED;
        this.expiredAt = LocalDateTime.now();
    }

    public void markAsCancelled() {
        this.status = CouponIssueStatus.CANCELED;
    }
}
