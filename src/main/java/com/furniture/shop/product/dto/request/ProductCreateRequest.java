package com.furniture.shop.product.dto.request;

import com.furniture.shop.category.entity.Category;
import com.furniture.shop.product.entity.Product;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ProductCreateRequest {
    @NotBlank(message = "상품명은 필수입니다.")
    private String name;

    @NotBlank(message = "카테고리는 필수입니다.")
    private Long categoryId;

    @Size(max = 100, message = "상품 설명은 최대 100자 입니다.")
    private String description;

    @Min(value = 100, message = "상품 가격은 최소 100원 이상이어야 합니다.")
    private int price;

    private List<InventoryRequest> options;
    @Getter
    @NoArgsConstructor
    public static class InventoryRequest {
        private int optionName;
        private int optQuantity;
    }
}
