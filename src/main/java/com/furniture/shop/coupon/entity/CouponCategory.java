package com.furniture.shop.coupon.entity;

import com.furniture.shop.category.entity.Category;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor
@IdClass(CouponCategoryId.class)//@IdClass 버전 (RDB에 가까운 방법)  //다른버전으로 @Embeddable @EmbeddedId 설정 버전(객체 지향에 더 가까움 ?)
public class CouponCategory {

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "coupon_id")
    private Coupon coupon;

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;
}

