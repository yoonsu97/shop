package com.furniture.shop.cart.dto;

import com.furniture.shop.cart.entity.CartItem;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
@AllArgsConstructor
public class CartResponse {

    private List<CartItemResponse> items;

    private int totalPrice;
    private int totalCount;
}
