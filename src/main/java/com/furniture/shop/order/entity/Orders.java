package com.furniture.shop.order.entity;

import com.furniture.shop.global.common.entity.BaseTimeEntity;
import com.furniture.shop.global.vo.Address;
import com.furniture.shop.member.entity.Member;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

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

    // 옵션 조합 SKU의 묶음
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> orderItems = new ArrayList<>();

    @Embedded
    private Address address;

    private String receiverName;
    private String receiverPhone;

    private int totalPrice = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status = OrderStatus.PENDING;

    public Orders(Member member, Address address, String receiverName, String receiverPhone) {
        this.member = member;
        this.address = address;
        this.receiverName = receiverName;
        this.receiverPhone = receiverPhone;
    }

    // 주문 상태 변경
    public void changeStatus(OrderStatus status) {
        this.status = status;
    }

    // 연관 관계
    public void addOrderItem(OrderItem orderItem) {
        this.orderItems.add(orderItem);
        orderItem.assignOrder(this);
    }

    // 금액 계산
    public void updatePrice() {
        this.totalPrice = orderItems.stream()
                .mapToInt(OrderItem::getTotalPrice)
                .sum();
    }
//    // 총 상품 금액
//    public int getTotalPrice() {
//        return orderItems.stream()
//                .mapToInt(item -> item.getOrderPrice() * item.getQuantity())
//                .sum();
//    }
}
