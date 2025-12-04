package com.furniture.shop.order.mapper;

import com.furniture.shop.order.dto.request.OrderCreateRequest;
import com.furniture.shop.order.dto.response.OrderItemResponse;
import com.furniture.shop.order.dto.response.OrderListResponse;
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

//    @Mapping(target = "productId", expression = "java(item.getInventory().getProduct().getId())")
//    @Mapping(target = "productImage", qualifiedByName = "thumbnailOrDefault")
//    @Mapping(target = "optionName", expression = "java(String.valueOf(item.getInventory().getOptionName()))")
    @Mapping(target = "productName", expression = "java(orderItem.getInventory().getProduct().getName())")
    @Mapping(target = "optionName",
            expression = "java(orderItem.getInventory().getOptionName())")
    OrderItemResponse toOrderItemResponse(OrderItem orderItem);

    List<OrderItemResponse> toOrderItemResponseList(List<OrderItem> items);

    Orders toOrders(OrderCreateRequest request);
    @Mapping(target = "firstThumbnail", expression = "java(getFirstThumbnail(orders))")
    @Mapping(target = "firstItemName", expression = "java(getFirstItemName(orders))")
    @Mapping(target = "orderDate", expression = "java( orders.getOrderDate().format( java.time.format.DateTimeFormatter.ofPattern(\"yyyy-MM-dd HH:mm\") ) )")
    @Mapping(target = "itemCount", expression = "java(orders.getOrderItems().size())")
    @Mapping(target = "memberEmail", source = "member.email")
    @Mapping(target = "totalPrice", source = "finalPrice")
    @Mapping(target = "status", source = "status")
    OrderListResponse toOrderListResponse(Orders orders);

    // 첫번째 상품명 추출
    default String getFirstItemName(Orders order) {
        if (order.getOrderItems() == null || order.getOrderItems().isEmpty()) {
            return "";
        }
        return order.getOrderItems().get(0).getInventory().getProduct().getName();
    }

    default String getFirstThumbnail(Orders order) {
        if (order.getOrderItems().isEmpty()) return null;

        var product = order.getOrderItems().get(0)
                .getInventory()
                .getProduct();

        if (product.getProductImages() == null || product.getProductImages().isEmpty())
            return null;

        return product.getProductImages().get(0).getUrl();
    }
    /* =========================================================
     * 헬퍼 메서드 1: 상품 이미지 추출 (기본 이미지 제공)
     * ========================================================= */
//    @Named("thumbnailOrDefault")
//    default String extractThumbnail(OrderItem item) {
//
//        final String DEFAULT = "/images/no-image.jpg";
//
//        if (item == null) return DEFAULT;
//        if (item.getInventory() == null) return DEFAULT;
//        if (item.getInventory().getProduct() == null) return DEFAULT;
//
//        List<ProductImage> images = item.getInventory().getProduct().getProductImages();
//
//        if (images == null || images.isEmpty()) return DEFAULT;
//
//        return images.get(0).getUrl();
//    }
//
//
//    /* =========================================================
//     * 헬퍼 메서드 2: 주문 목록용 대표 이미지 (기본 이미지 제공)
//     * ========================================================= */
//    @Named("firstOrderThumbnailOrDefault")
//    default String extractOrderThumbnail(Orders orders) {
//
//        final String DEFAULT = "/images/no-image.jpg";
//
//        if (orders.getOrderItems().isEmpty()) return DEFAULT;
//
//        OrderItem firstItem = orders.getOrderItems().get(0);
//
//        // 재사용 (중복 제거)
//        return extractThumbnail(firstItem);
//    }

    // DB에 계속 들어가는 현상이 일어날수 있지않을까 ? 그리고 대부분 프론트쪽에서 처리하기도하고 백엔드에서는 noImage 처리 이렇게 검색
}
