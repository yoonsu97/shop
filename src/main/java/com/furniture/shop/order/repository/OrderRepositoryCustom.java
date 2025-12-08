package com.furniture.shop.order.repository;

import com.furniture.shop.order.dto.request.OrderSearchCondition;
import com.furniture.shop.order.dto.response.OrderListResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;

public interface OrderRepositoryCustom {
    Page<OrderListResponse> searchOrders(OrderSearchCondition condition, Pageable pageable);
}
