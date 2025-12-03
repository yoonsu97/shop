package com.furniture.shop.order.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class OrderItemResponse {

    private Long id;
    private String productName;
    private String productImage;
    private String optionName;
    private int count;
    private int quantity;       // 주문 수량
    private int orderPrice;     // 해당 상품 구매가
    private int totalPrice;

}
