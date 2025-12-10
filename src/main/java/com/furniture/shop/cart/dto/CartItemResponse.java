package com.furniture.shop.cart.dto;

import com.furniture.shop.product.entity.Inventory;
import com.furniture.shop.product.entity.Product;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;


@Getter
@Builder
@AllArgsConstructor
@Setter
public class CartItemResponse {

    private Long cartItemId;

    private Long productId;
    private String productName;

    private Long inventoryId;
    private String optionName;
    private int stock;
    private int quantity;
    private int price;
    private int totalPrice;

    private String thumbnailUrl;  // 대표 이미지 1개
}
