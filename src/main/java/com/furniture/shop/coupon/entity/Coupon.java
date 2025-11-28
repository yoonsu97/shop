package com.furniture.shop.coupon.entity;

import com.furniture.shop.global.common.entity.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@NoArgsConstructor
public class Coupon extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CouponType type;

    @Column(nullable = false, precision = 2, scale = 2) // DECIMAL(2,2)
    private BigDecimal discountValue;

    private Integer maxDiscount;             //최대 할인 금액

    private Integer minOrderPrice;           //쿠폰 적용 최소 주문 금액

    @Column(nullable = false)                //쿠폰 사용 시작일
    private LocalDateTime validFrom;

    @Column(nullable = false)                //쿠폰 사용 종료일
    private LocalDateTime validTo;

    private Integer issueLimit;              // NULL이면 무제한 (배송비 무료 쿠폰은 무제한이다)

    private Integer perMemberLimit = 1;      // 리밋 제한

    @Column(nullable = false)
    private boolean canOverlap = false;      //다른 쿠폰과 중복이 가능한가 중복여부

    // -----------------------------
    // 연관 관계
    // -----------------------------
    @OneToMany(mappedBy = "coupon", cascade = CascadeType.ALL, orphanRemoval = true)   //쿠폰발급
    private Set<CouponIssue> issuedCoupons = new HashSet<>();

    @OneToMany(mappedBy = "coupon", cascade = CascadeType.ALL, orphanRemoval = true)   //특정 카테고리에 적용되는 쿠폰을 관리
    private Set<CouponCategory> categories = new HashSet<>();

    @OneToMany(mappedBy = "coupon", cascade = CascadeType.ALL, orphanRemoval = true)   //특정 상품에 적용되는 쿠폰을 관리
    private Set<CouponProduct> products = new HashSet<>();

    public static Coupon createCoupon(
            CouponType type,
            BigDecimal discountValue,
            Integer maxDiscount,
            Integer minOrderPrice,
            LocalDateTime validFrom,
            LocalDateTime validTo,
            Integer issueLimit,
            Integer perMemberLimit,
            boolean canOverlap
    ) {
        Coupon coupon = new Coupon();
        coupon.type = type;
        coupon.discountValue = discountValue;
        coupon.maxDiscount = maxDiscount;
        coupon.minOrderPrice = minOrderPrice;
        coupon.validFrom = validFrom;
        coupon.validTo = validTo;
        coupon.issueLimit = issueLimit;
        coupon.perMemberLimit = perMemberLimit != null ? perMemberLimit : 1;
        coupon.canOverlap = canOverlap;
        return coupon;
    }
}
