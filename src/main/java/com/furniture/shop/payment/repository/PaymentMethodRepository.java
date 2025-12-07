package com.furniture.shop.payment.repository;

import com.furniture.shop.payment.entity.PaymentMethod;
import com.furniture.shop.payment.entity.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentMethodRepository extends JpaRepository<PaymentMethod, Long> {

    Optional<PaymentMethod> findByCode(String code);
    boolean existsByCode(String code);
}
