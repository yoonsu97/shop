package com.furniture.shop.order.repository;

import com.furniture.shop.order.entity.Delivery;
import com.furniture.shop.order.entity.Orders;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DeliveryRepository extends JpaRepository<Delivery, Long> {

    Optional<Delivery> findByOrder(Orders order);
}
