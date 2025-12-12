package com.furniture.shop.order.entity;

import com.furniture.shop.global.common.entity.BaseTimeEntity;
import com.furniture.shop.global.vo.Address;
import com.furniture.shop.member.entity.Member;
import jakarta.persistence.*;
import lombok.*;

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


    // 옵션 조합 SKU의 묶음
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> orderItems = new ArrayList<>();

    @Column(nullable = false)
    private LocalDateTime orderDate;

    @Embedded
    private Address address;

    private int totalItemPrice;
    private int finalPrice;

    private String receiverName;
    private String receiverPhone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status = OrderStatus.PENDING;

    @OneToOne(mappedBy = "order", fetch = FetchType.LAZY)
    private Delivery delivery;
    private int deliveryFee;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentMethod paymentMethod;


    public Orders(Member member, Address address, String receiverName, String receiverPhone) {
        this.member = member;
        this.address = address;
        this.receiverName = receiverName;
        this.receiverPhone = receiverPhone;
        this.orderDate = LocalDateTime.now();
    }
//    public void setOrderDate(LocalDateTime orderDate) {
//        this.orderDate = orderDate;
//    }
    public static Orders create(Member member, Address address, String receiverName, String receiverPhone) {
        return new Orders(member, address, receiverName, receiverPhone);
    }
    public void setDelivery(Delivery delivery) {
        this.delivery = delivery;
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

    public void updatePrice() {
        this.totalItemPrice = orderItems.stream()
                .mapToInt(OrderItem::getTotalPrice)
                .sum();

        this.finalPrice = this.totalItemPrice; // 쿠폰이 없다면 동일
    }
    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public void cancelByPayment() {
        this.status = OrderStatus.CANCELED;
    }

    public void cancel() {
        this.status = OrderStatus.CANCELED;
    }

    public void setDeliveryFee(int deliveryFee) {
        this.deliveryFee = deliveryFee;
    }

    public void calculateFinalPrice() {
        this.finalPrice = this.totalItemPrice + this.deliveryFee;
    }
//    // 총 상품 금액
//    public int getTotalPrice() {
//        return orderItems.stream()
//                .mapToInt(item -> item.getOrderPrice() * item.getQuantity())
//                .sum();
//    }
}
