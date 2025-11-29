package com.furniture.shop.order.dto.response;

import com.furniture.shop.order.entity.OrderStatus;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class OrderListResponse {

    private Long orderId;
    private String orderDate;
    private OrderStatus status;

    private int totalPrice;
    private int itemCount;

    private String firstThumbnail;   // 첫 번째 상품 이미지

}
