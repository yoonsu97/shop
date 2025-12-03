package com.furniture.shop.order.dto.response;

import com.furniture.shop.order.entity.OrderStatus;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class OrderListResponse {

    private Long id;
    private String memberEmail;
    private String orderDate;
    private OrderStatus status;

    private int totalPrice;
    private String firstItemName;
    private int itemCount;           // 수량
    private String firstThumbnail;   // 첫 번째 상품 이미지
}
