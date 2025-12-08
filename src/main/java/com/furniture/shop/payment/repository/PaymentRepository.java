package com.furniture.shop.payment.repository;

import com.furniture.shop.order.entity.Orders;
import com.furniture.shop.payment.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByOrder(Orders order);

    Optional<Payment> findByPgPaymentKey(String pgPaymentKey);

    Optional<Payment> findByOrderId(Long orderId);
}
