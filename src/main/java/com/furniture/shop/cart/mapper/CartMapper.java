package com.furniture.shop.cart.mapper;

import com.furniture.shop.cart.dto.CartItemResponse;
import com.furniture.shop.cart.dto.CartResponse;
import com.furniture.shop.cart.entity.Cart;
import com.furniture.shop.cart.entity.CartItem;
import com.furniture.shop.product.entity.ProductImage;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CartMapper {
    @Mapping(source = "id", target = "cartItemId")
    @Mapping(target = "productName", expression = "java(cartItem.getProduct().getName())")
    @Mapping(target = "totalPrice", expression = "java(cartItem.getPrice() * cartItem.getQuantity())")
    @Mapping(target = "thumbnailUrl", expression = "java(cartItem.getProduct().getImageUrl())")
    @Mapping(target = "stock", expression = "java(cartItem.getInventory().getOptQuantity())")
    @Mapping(target = "productId", expression = "java(cartItem.getProduct().getId())")
    CartItemResponse toCartItemResponse(CartItem cartItem);

    @Mapping(target = "items", expression = "java(itemList(cart.getItems()))")
    @Mapping(target = "totalPrice", expression = "java(cart.calculateTotalPrice())")
    @Mapping(target = "totalCount", expression = "java(cart.getItems().size())")
    List<CartItemResponse> toCartItemResponseList(List<CartItem> items);


    default CartResponse toCartResponse(Cart cart) {

        List<CartItemResponse> itemResponses =
                cart.getItems().stream()
                        .map(this::toCartItemResponse)
                        .toList();

        return CartResponse.builder()
                .items(itemResponses)
                .totalPrice(cart.calculateTotalPrice())
                .totalCount(cart.calculateTotalCount())
                .build();
    }

    default List<CartItemResponse> itemList(List<CartItem> items) {
        return items.stream()
                .map(this::toCartItemResponse)
                .toList();
    }

    @Named("firstImage")
    default String extractThumbnail(com.furniture.shop.product.entity.Product product) {

        final String DEFAULT = "/images/no-image.jpg";

        if (product == null) return DEFAULT;

        List<ProductImage> images = product.getProductImages();
        if (images == null || images.isEmpty()) return DEFAULT;

        return images.get(0).getUrl();
    }
}
