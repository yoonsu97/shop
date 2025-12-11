package com.furniture.shop.product.dto.response;

//import com.furniture.shop.category.dto.CategoryProductResponse;

import com.furniture.shop.category.entity.Category;
import lombok.*;

import java.time.LocalDateTime;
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

//public record ProductResponse(
//        Long id,
//        String name,
//        Category category,
//        String description,
//        int price,
//        int totalQuantity,
//        boolean isVisible,
//        List<InventoryResponse> inventories,
//        List<String> imageUrls,
//        java.time.LocalDateTime createdAt
//)
//{
//    public ProductResponse(
//            Long id,
//            String name,
//            Category category,
//            String description,
//            int price,
//            int totalQuantity,
//            boolean isVisible,
//            List<InventoryResponse> inventories,
//            List<String> imageUrls,
//            java.time.LocalDateTime createdAt
//    ) {
//        this.id = id;
//        this.name = name;
//        this.category = category;
//        this.description = description;
//        this.price = price;
//        this.totalQuantity = totalQuantity;
//        this.isVisible = isVisible;
//        this.inventories = inventories != null ? inventories : java.util.List.of();
//        this.imageUrls = imageUrls != null ? imageUrls : List.of();
//        this.createdAt = createdAt;
//    }
//}

//public record ProductResponse(
//        Long id,
//        String name,
//        Category category,
//        String description,
//        int price,
//        int totalQuantity,
//        boolean isVisible,
//        List<InventoryResponse> inventories,
//        List<String> imageUrls,
//        java.time.LocalDateTime createdAt
//)
//{
//    //매개변수 재선언x
//    public ProductResponse {
//
//        inventories = inventories != null ? inventories : java.util.List.of();
//        imageUrls = imageUrls != null ? imageUrls : java.util.List.of();
//    }
//}
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductResponse {

    private Long id;
    private String name;
    private Category category;
    private String description;
    private int price;
    private int totalQuantity;
    private Boolean isVisible;
    private List<InventoryResponse> inventories;
    private String imageUrl;
    private LocalDateTime createdAt;
    private LocalDateTime deletedAt;
}