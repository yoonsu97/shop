package com.furniture.shop.payment.entity;

import com.furniture.shop.global.common.entity.BaseTimeEntity;
import com.furniture.shop.order.entity.Orders;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor
public class Payment extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "payment_id")
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Orders order;

    @Column(nullable = false)
    private int amount;

    @Column(nullable = false, length = 20)
    private String method;  //결제 수단

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    @Column(unique = true, length = 100)
    private String transactionId;

    // 생성 메서드
    // -----------------------------
    public static Payment createPayment(Orders order, int amount, String method) {
        Payment payment = new Payment();
        payment.order = order;
        payment.amount = amount;
        payment.method = method;
        payment.paymentStatus = PaymentStatus.PENDING;
        return payment;
    }

    // 결제 완료 처리
    public void markAsSuccess(String transactionId) {
        this.paymentStatus = PaymentStatus.SUCCESS;
        this.transactionId = transactionId;
    }

    // 결제 실패 처리
    public void markAsFailed() {
        this.paymentStatus = PaymentStatus.FAILED;
    }

    // 결제 취소 처리
    public void markAsCancelled() {
        this.paymentStatus = PaymentStatus.CANCELLED;
    }

}
