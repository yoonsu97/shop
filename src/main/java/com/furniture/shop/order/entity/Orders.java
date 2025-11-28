package com.furniture.shop.order.entity;

import com.furniture.shop.coupon.entity.CouponIssue;
import com.furniture.shop.global.common.entity.BaseTimeEntity;
import com.furniture.shop.member.entity.Member;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "orders")
public class Orders extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "coupon_issue_id")
    private CouponIssue couponIssue;

    @Column(nullable = false)
    private int discountAmount = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status = OrderStatus.PENDING;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private List<OrderItem> orderItems = new ArrayList<>();

    public Orders(Member member) {
        this.member = member;
    }

    // 주문 생성
    public static Orders createOrder(
            Member member,
            List<OrderItem> orderItems,
            int discountAmount,
            CouponIssue couponIssue
    ) {
        Orders orders = new Orders(member);

        orders.discountAmount = discountAmount;
        orders.couponIssue = couponIssue;
        orders.status = OrderStatus.PENDING;

        for (OrderItem item : orderItems) {
            orders.addOrderItem(item);
        }

        return orders;
    }

    // 주문 상태 변경
    public void markAsPaid() {
        this.status = OrderStatus.PAID;
    }

    public void markAsPreparing() {
        this.status = OrderStatus.PREPARING;
    }

    public void markAsShipping() {
        this.status = OrderStatus.SHIPPING;
    }

    public void markAsDelivered() {
        this.status = OrderStatus.DELIVERED;
    }

    public void markAsCancelled() {
        this.status = OrderStatus.CANCELED;
    }

    // 연관 관계
    public void addOrderItem(OrderItem orderItem) {
        orderItems.add(orderItem);
        orderItem.assignOrder(this);
    }

    public void assignCouponIssue(CouponIssue couponIssue) {
        this.couponIssue = couponIssue;
    }

    // 총 상품 금액
    public int getTotalPrice() {
        return orderItems.stream()
                .mapToInt(item -> item.getOrderPrice() * item.getQuantity())
                .sum();
    }
}
