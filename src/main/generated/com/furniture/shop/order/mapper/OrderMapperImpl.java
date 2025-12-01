package com.furniture.shop.order.mapper;

import com.furniture.shop.order.dto.response.OrderItemResponse;
import com.furniture.shop.order.dto.response.OrderListResponse;
import com.furniture.shop.order.dto.response.OrderResponse;
import com.furniture.shop.order.entity.OrderItem;
import com.furniture.shop.order.entity.Orders;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-11-30T05:15:19+0900",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.8 (Oracle Corporation)"
)
@Component
public class OrderMapperImpl implements OrderMapper {

    @Override
    public OrderResponse toOrderResponse(Orders orders) {
        if ( orders == null ) {
            return null;
        }

        OrderResponse orderResponse = new OrderResponse();

        orderResponse.setStatus( orders.getStatus() );
        orderResponse.setReceiverName( orders.getReceiverName() );
        orderResponse.setReceiverPhone( orders.getReceiverPhone() );
        orderResponse.setAddress( orders.getAddress() );

        return orderResponse;
    }

    @Override
    public OrderItemResponse toOrderItemResponse(OrderItem orderItem) {
        if ( orderItem == null ) {
            return null;
        }

        OrderItemResponse orderItemResponse = new OrderItemResponse();

        orderItemResponse.setQuantity( orderItem.getQuantity() );
        orderItemResponse.setOrderPrice( orderItem.getOrderPrice() );
        orderItemResponse.setTotalPrice( orderItem.getTotalPrice() );

        return orderItemResponse;
    }

    @Override
    public OrderListResponse toOrderListResponse(Orders orders) {
        if ( orders == null ) {
            return null;
        }

        OrderListResponse orderListResponse = new OrderListResponse();

        orderListResponse.setStatus( orders.getStatus() );
        orderListResponse.setTotalPrice( orders.getTotalPrice() );

        return orderListResponse;
    }
}
