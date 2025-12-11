package com.furniture.shop.product.dto.request;

import com.furniture.shop.category.entity.Category;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductCreateRequest {

    private Long id;  // ★ 등록/수정 구분용

    //@NotBlank(message = "대분류 카테고리는 필수로 입력되어야 합니다.")
    private Category parentCategory;

    //@NotBlank(message = "소분류 카테고리는 필수로 입력되어야 합니다.")
    private Category category;

    @NotBlank(message = "상품명은 필수입니다.")
    private String name;

//    @NotEmpty(message = "카테고리는 필수로 입력되어야 합니다.")
//    private List<Long> categoryIds;
//    private Category category;;

    @NotNull
    private Boolean isVisible;// 신규 등록 기본값

    @NotNull(message = "가격은 필수입니다.")
    @Min(value = 100, message = "상품 가격은 최소 100원 이상이어야 합니다.")
    private int price;

    @Size(max = 100, message = "상품 설명은 최대 100자 입니다.")
    private String description;

    //@NotBlank(message = "옵션은 최소 1개 이상이어야 합니다.")
    @Valid
    private List<InventoryCreateRequest> options = new ArrayList<>();

//    private List<String> imageUrls;
    //@NotEmpty(message = "상품 이미지는 필수로 등록해야 합니다.")
    private String imageUrl;

//    @NotEmpty(message = "상품 이미지는 필수로 등록해야 합니다.")
//    private String image;
private LocalDateTime deletedAt;
}
