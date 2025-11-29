package com.furniture.shop.order.dto.response;

import com.furniture.shop.global.vo.Address;
import com.furniture.shop.order.entity.OrderStatus;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter @Setter
public class OrderResponse {

    private Long orderId;
    private String orderDate;
    private OrderStatus status;

    private String receiverName;
    private String receiverPhone;

    private Address address;

    private List<OrderItemResponse> items;


    private int totalItemPrice;
    private int finalPrice;
}
