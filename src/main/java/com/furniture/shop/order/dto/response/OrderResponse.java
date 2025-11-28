package com.furniture.shop.order.dto.response;

import com.furniture.shop.global.vo.Address;
import com.furniture.shop.order.entity.OrderStatus;
import lombok.Getter;

import java.util.List;

@Getter
public class OrderResponse {

    private Long orderId;
    private String orderDate;
    private OrderStatus status;

    private Address address;

    private List<OrderItemResponse> items;

    private int discountAmount;
    private int totalItemPrice;
    private int finalPrice;

    private String couponName;
}
