package com.furniture.shop.product.dto.response;

import com.furniture.shop.category.dto.CategoryProductResponse;
import com.furniture.shop.category.entity.CategoryProduct;
import com.furniture.shop.product.entity.Inventory;
import com.furniture.shop.product.entity.Product;
import com.furniture.shop.product.entity.ProductImage;
import com.furniture.shop.review.entity.Review;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;
import java.util.stream.Collectors;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponse {
    private Long id;
    private String name;
    private List<CategoryProductResponse> categories;
    private String description;
    private int price;
    private int totalQuantity;
    private boolean visible;    //Lombok getter isVisible() vs isIsVisible() 문제 방지

//    private List<InventoryResponse> inventories;  //-- 질문 : InventoryResponse를 별돌 만들어햘지 모르겠음
    private List<String> imageUrls;
    private Double averageRating;
    private int reviewCount;

    @Mapper(componentModel = "spring")
    public interface ProductMapper {

        @Mapping(source = "isVisible", target = "visible")
        @Mapping(source = "categoryProducts", target = "categories")
        @Mapping(source = "productImages", target = "imageUrls", qualifiedByName = "mapImagesToUrls")
        @Mapping(source = "inventories", target = "inventories")
        @Mapping(target = "averageRating", expression = "java(calculateAverageRating(product))")
        @Mapping(target = "reviewCount", expression = "java(product.getReviews().size())")
        ProductResponse toDto(Product product);

        List<ProductResponse> toDtoList(List<Product> products);

        // CategoryProduct → CategoryProductResponse
        default List<CategoryProductResponse> mapCategoryProducts(List<CategoryProduct> categoryProducts) {
            return categoryProducts.stream()
                    .map(cp -> new CategoryProductResponse(cp.getId(), cp.getCategory().getName()))
                    .collect(Collectors.toList());
        }

        // ProductImage → URL
//        @Named("mapImagesToUrls")
//        default List<String> mapImagesToUrls(List<ProductImage> images) {
//            return images.stream()
//                    .map(ProductImage::getImageUrl)
//                    .collect(Collectors.toList());
//        }
//
//        // Inventory → InventoryResponse
//        default List<InventoryResponse> mapInventories(List<Inventory> inventories) {
//            return inventories.stream()
//                    .map(inv -> new InventoryResponse(inv.getId(), inv.getOptionName(), inv.getQuantity()))
//                    .collect(Collectors.toList());
//        }
//
//        // 리뷰 평균 계산
//        default Double calculateAverageRating(Product product) {
//            if (product.getReviews().isEmpty()) return null;
//            return product.getReviews().stream()
//                    .mapToInt(Review::getRating)
//                    .average()
//                    .orElse(0.0);
//        }
    }
}
