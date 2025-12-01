package com.furniture.shop.order.dto.response;

import com.furniture.shop.global.vo.Address;
import com.furniture.shop.order.entity.DeliveryStatus;
import com.furniture.shop.order.entity.OrderStatus;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter @Setter
public class OrderResponse {

    private Long id;
    private Long memberId;
    private String orderDate;
    private OrderStatus status;

    private String receiverName;
    private String receiverPhone;

    private DeliveryStatus deliveryStatus;
    private String trackingNumber;
    private String carrier;

    private Address address;

    private List<OrderItemResponse> orderItems;

    private int totalItemPrice;
    private int finalPrice;
}
