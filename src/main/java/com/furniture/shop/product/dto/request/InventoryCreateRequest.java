package com.furniture.shop.product.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class InventoryCreateRequest {
    @NotBlank(message = "상품옵션은 하나이상 필수입니다.")
    @Size(max = 100, message = "상품 설명은 최대 100자 입니다.")
    private String optionName;

    @NotNull(message = "옵션 재고는 필수입니다.")
    @Min(value = 0, message = "재고는 0개 이상이어야 합니다.")
    private int optQuantity;
}
