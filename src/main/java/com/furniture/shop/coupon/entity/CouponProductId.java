package com.furniture.shop.coupon.entity;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Objects;

@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class CouponProductId implements Serializable {

    private Long coupon;
    private Long product;

//    @Override
//    public boolean equals(Object o) {
//        if (this == o) return true;
//        if (!(o instanceof CouponProductId)) return false;
//        CouponProductId that = (CouponProductId) o;
//        return Objects.equals(coupon, that.coupon) && Objects.equals(product, that.product);
//    }

//    @Override
//    public int hashCode() {
//        return Objects.hash(coupon, product);
//    }
}
