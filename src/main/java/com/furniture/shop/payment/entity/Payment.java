package com.furniture.shop.payment.entity;

import com.furniture.shop.global.common.entity.BaseTimeEntity;
import com.furniture.shop.order.entity.Orders;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor
@Setter
public class Payment extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "payment_id")
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Orders order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "method_id", nullable = false)
    private PaymentMethod method;

    @Column(nullable = false)
    private int amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    @Column(unique = true, length = 100)
    private String pgPaymentKey;

    private LocalDateTime approvedAt;
    private LocalDateTime cancelledAt;

    // 생성 메서드
    // -----------------------------
    public static Payment createPayment(Orders order, PaymentMethod method) {
        Payment payment = new Payment();
        payment.order = order;
        payment.method = method;
        payment.amount = order.getFinalPrice();
        payment.paymentStatus = PaymentStatus.PENDING;
        return payment;
    }

    // 결제 완료 처리
    public void markAsSuccess(String transactionId) {
        this.paymentStatus = PaymentStatus.SUCCESS;
        this.pgPaymentKey = transactionId;
        this.approvedAt = LocalDateTime.now(); //금융 관련 기록에서는 거의 필수
    }

    // 결제 실패 처리
    public void markAsFailed() {
        this.paymentStatus = PaymentStatus.FAILED;
    }

    // 결제 취소 처리
    public void markAsCanceled() {
        this.paymentStatus = PaymentStatus.CANCELED;
    }

    public void setPgPaymentKey(String key) {
        this.pgPaymentKey = key;
    }

    public boolean isPaid() {
        return this.paymentStatus == PaymentStatus.SUCCESS;
    }

    public void cancel() {
        this.paymentStatus = PaymentStatus.CANCELED;
    }
}

