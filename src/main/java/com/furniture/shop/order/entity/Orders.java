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

    public static Orders create(Member member, Address address, String receiverName, String receiverPhone) {
        return new Orders(member, address, receiverName, receiverPhone);
    }

    public void changeStatus(OrderStatus status) {
        this.status = status;
    }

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

    public void cancelByPayment() {
        this.status = OrderStatus.CANCELED;
    }

    public void cancel() {
        if (this.status == OrderStatus.CANCELED) {
            throw new IllegalStateException("이미 취소된 주문입니다.");
        }
        if (this.status == OrderStatus.DELIVERED) {
            throw new IllegalStateException("배송 완료된 주문은 취소할 수 없습니다.");
        }
        // 재고 복구
        this.orderItems.forEach(item ->
                item.getInventory().increaseStock(item.getCount())
        );
        this.status = OrderStatus.CANCELED;
    }

    public void calculateFinalPrice() {
        this.finalPrice = this.totalItemPrice + this.deliveryFee;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public void setDeliveryFee(int deliveryFee) {
        this.deliveryFee = deliveryFee;
    }

    public void setDelivery(Delivery delivery) {
        this.delivery = delivery;
    }
}
