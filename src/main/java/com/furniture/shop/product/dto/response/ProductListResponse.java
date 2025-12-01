package com.furniture.shop.product.dto.response;

//import com.furniture.shop.category.dto.CategoryProductResponse;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@NoArgsConstructor
public class ProductListResponse {
    private Long id;
    private String name;
    //private List<CategoryProductResponse> categories;
    private int price;
    private int totalQuantity;
    private boolean visible;    //Lombok getter isVisible() vs isIsVisible() 문제 방지

    private List<InventoryResponse> inventories;
    private List<String> imageUrls;
    //후순위
//    private Double averageRating;
//    private int reviewCount;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
