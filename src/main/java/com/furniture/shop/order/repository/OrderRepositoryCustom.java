package com.furniture.shop.order.repository;

import com.furniture.shop.order.dto.request.OrderSearchCondition;
import com.furniture.shop.order.dto.response.OrderAdminResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;

public interface OrderRepositoryCustom {
    Page<OrderAdminResponse> searchOrders(OrderSearchCondition condition, Pageable pageable);
}
