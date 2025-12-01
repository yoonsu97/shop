package com.furniture.shop.product.dto.response;

//import com.furniture.shop.category.dto.CategoryProductResponse;

import java.util.List;

/*
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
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
*/

public record ProductResponse(
        Long id,
        String name,
        String description,
        int price,
        List<InventoryResponse> inventories,
        List<String> imageUrls
) {
    public ProductResponse(Long id, String name, String description, int price,
                           List<InventoryResponse> inventories, List<String> imageUrls) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.inventories = inventories != null ? inventories : List.of();
        this.imageUrls = imageUrls != null ? imageUrls : List.of();
    }
}