package com.furniture.shop.order.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderItemRequest {

    @NotNull(message = "상품 정보가 없습니다.")
    private Long inventoryId;

//    @NotNull(message = "옵션 정보가 없습니다.")    장바구니에서는 변경 안되는 시스템 옵션 잘못선택했으면 다시 선택해
//    private Long inventoryId;

    @Min(value = 1, message = "수량은 최소 1개 이상이어야 합니다.")
    private int quantity;
}
