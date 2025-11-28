package com.furniture.shop.order.dto.response;

import com.furniture.shop.global.vo.Address;
import com.furniture.shop.order.entity.OrderStatus;

import java.util.List;

public class OrderResponse {

    private Long orderId;
    private String orderDate;
    private OrderStatus status;

    private Address address;

    private List<OrderItemResponse> items;


}
