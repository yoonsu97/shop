package com.furniture.shop.order.mapper;

import com.furniture.shop.order.dto.response.OrderItemResponse;
import com.furniture.shop.order.dto.response.OrderListResponse;
import com.furniture.shop.order.dto.response.OrderResponse;
import com.furniture.shop.order.entity.OrderItem;
import com.furniture.shop.order.entity.Orders;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    OrderResponse toOrderResponse(Orders orders);

    OrderItemResponse toOrderItemResponse(OrderItem orderItem);

    OrderListResponse toOrderListResponse(Orders orders);


}
