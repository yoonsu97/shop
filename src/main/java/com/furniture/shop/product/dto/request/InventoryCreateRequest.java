package com.furniture.shop.product.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class InventoryCreateRequest {
    @NotBlank(message = "상품옵션은 하나이상 필수입니다.")
    private String optionName;

    @NotNull(message = "옵션 재고는 필수입니다.")
    private Integer optQuantity;

    // 폼 전용 DTO
    public class InventoryForm {
        private String optionName;  // 재고 옵션명
        private Integer optQuantity; // 수량
        // getter, setter
    }
}
