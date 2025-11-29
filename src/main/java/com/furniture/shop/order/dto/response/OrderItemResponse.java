package com.furniture.shop.order.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class OrderItemResponse {

    private Long productId;
    private String productName;
    private String productImage;

    private int optionName; // FIXME : 이것도 수정 필요 아마도 STRING 값
    private int quantity;       // 주문 수량
    private int orderPrice;     // 해당 상품 구매가
    private int totalPrice;

}
