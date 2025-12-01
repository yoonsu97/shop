package com.furniture.shop.cart.repository;

import com.furniture.shop.cart.entity.Cart;
import com.furniture.shop.cart.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
}
