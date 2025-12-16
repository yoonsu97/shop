package com.furniture.shop.order.mapper;

import com.furniture.shop.order.dto.request.OrderCreateRequest;
import com.furniture.shop.order.dto.response.OrderAdminResponse;
import com.furniture.shop.order.dto.response.OrderItemResponse;
import com.furniture.shop.order.dto.response.OrderAdminResponse;
import com.furniture.shop.order.dto.response.OrderResponse;
import com.furniture.shop.order.entity.OrderItem;
import com.furniture.shop.order.entity.Orders;
import com.furniture.shop.product.entity.ProductImage;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE) //unmappedTargetPolicy 매핑 안해도 경고메세지 안뜬다 개발초기만쓰자
public interface OrderMapper {

    /*날짜 포맷 상수 */
    String FORMAT = "yyyy-MM-dd HH:mm";
    DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern(FORMAT);

    @Mapping(target = "memberId", source = "member.id")
    @Mapping(target = "orderDate", expression = "java( orders.getOrderDate().format( java.time.format.DateTimeFormatter.ofPattern(\"yyyy-MM-dd HH:mm\")))")
    OrderResponse toOrderResponse(Orders orders);

    @Mapping(target = "productImage", expression = "java(orderItem.getInventory().getProduct().getImageUrl())")
    @Mapping(target = "productName", expression = "java(orderItem.getInventory().getProduct().getName())")
    @Mapping(target = "optionName", expression = "java(orderItem.getInventory().getOptionName())")
    OrderItemResponse toOrderItemResponse(OrderItem orderItem);

    List<OrderItemResponse> toOrderItemResponseList(List<OrderItem> items);

    @Mapping(target = "firstThumbnail", expression = "java(orders.getOrderItems().get(0).getInventory().getProduct().getImageUrl())")
    @Mapping(target = "firstItemName", expression = "java(getFirstItemName(orders))")
    @Mapping(target = "itemCount", expression = "java(orders.getOrderItems().size())")
    @Mapping(target = "memberEmail", source = "member.email")
    @Mapping(target = "totalPrice", source = "finalPrice")
    @Mapping(target = "status", source = "status")
    OrderAdminResponse toOrderListResponse(Orders orders);

    // 첫번째 상품명 추출
    default String getFirstItemName(Orders order) {
        if (order.getOrderItems() == null || order.getOrderItems().isEmpty()) {
            return "";
        }
        return order.getOrderItems().get(0).getInventory().getProduct().getName();
    }
}
