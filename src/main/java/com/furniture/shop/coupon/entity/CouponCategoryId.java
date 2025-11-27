package com.furniture.shop.coupon.entity;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Objects;

@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class CouponCategoryId implements Serializable {

    private Long coupon;
    private Long category;

//    @Override
//    public boolean equals(Object o) {
//        if (this == o) return true;
//        if (!(o instanceof CouponCategoryId)) return false;
//        CouponCategoryId that = (CouponCategoryId) o;
//        return Objects.equals(coupon, that.coupon) && Objects.equals(category, that.category);
//    }
//
//    @Override
//    public int hashCode() {
//        return Objects.hash(coupon, category);
//    }
}

