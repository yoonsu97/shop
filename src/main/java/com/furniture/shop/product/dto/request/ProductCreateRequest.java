package com.furniture.shop.product.dto.request;

import jakarta.validation.constraints.*;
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

//    @NotEmpty(message = "카테고리는 필수로 입력되어야 합니다.")
//    private List<Long> categoryIds;

    @NotBlank(message = "대분류 카테고리는 필수로 입력되어야 합니다.")
    private String parentCategory;
    @NotBlank(message = "소분류 카테고리는 필수로 입력되어야 합니다.")
    private String childCategory;

    private Boolean isVisible;

    @Size(max = 100, message = "상품 설명은 최대 100자 입니다.")
    private String description;

    @NotNull(message = "가격은 필수입니다.")
    @Min(value = 100, message = "상품 가격은 최소 100원 이상이어야 합니다.")
    private int price;

    @NotEmpty(message = "옵션은 최소 1개 이상이어야 합니다.")
    private List<InventoryCreateRequest> options;

    @NotEmpty(message = "상품 이미지는 필수로 등록해야 합니다.")
    private List<String> imageUrls;

}
