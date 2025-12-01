package com.furniture.shop.product.dto.response;

//import com.furniture.shop.category.dto.CategoryProductResponse;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@NoArgsConstructor
public class ProductResponse {
    private Long id;
    private String name;
    //private List<CategoryProductResponse> categories;
    private String description;
    private int price;

    private List<InventoryResponse> inventories;
    private List<String> imageUrls;
    //후순위
//    private Double averageRating;
//    private int reviewCount;
}
