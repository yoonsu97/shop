package com.furniture.shop.order.dto.response;

import com.furniture.shop.order.entity.OrderStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter @Setter
public class OrderAdminResponse {

    private Long id;
    private String memberEmail;
    private LocalDateTime orderDate;
    private OrderStatus status;

    private int totalPrice;
    private String firstItemName;
    private int itemCount;           // 수량
    private String firstThumbnail;   // 첫 번째 상품 이미지
}
