package com.furniture.shop.product.mapper;

//import com.furniture.shop.category.dto.CategoryProductResponse;
//import com.furniture.shop.category.entity.CategoryProduct;
import com.furniture.shop.product.dto.request.ProductCreateRequest;
import com.furniture.shop.product.dto.response.InventoryResponse;
import com.furniture.shop.product.dto.response.ProductListResponse;
import com.furniture.shop.product.dto.response.ProductResponse;
import com.furniture.shop.product.entity.Inventory;
import com.furniture.shop.product.entity.Product;
import com.furniture.shop.product.entity.ProductImage;
import org.mapstruct.*;
import org.springframework.data.domain.Page;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;


@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ProductMapper {

//    @Mapping(source = "categoryProducts", target = "categories")
//    @Mapping(source = "inventories", target = "inventories")
//    @Mapping(target = "averageRating", expression = "java(calculateAverageRating(product))")
//    @Mapping(target = "reviewCount", expression = "java(product.getReviews().size())")

    // ProductImage → URL
    @Named("mapImagesToUrls")
    default List<String> mapImagesToUrls(List<ProductImage> images) {
        if (images == null) return Collections.emptyList();
        return images.stream()
                .map(ProductImage::getUrl)
                .collect(Collectors.toList());
    }
    // 단건
    @Mapping(source = "isVisible", target = "isVisible")
    @Mapping(source = "inventories", target = "inventories")
//    @Mapping(source = "productImages", target = "imageUrls", qualifiedByName = "mapImagesToUrls")
    ProductResponse toProductResponse(Product product);

    ProductCreateRequest toCreateRequest(Product product);
    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "categoryName", source = "category.name")
//    @Mapping(source = "productImages", target = "imageUrls", qualifiedByName = "mapImagesToUrls")
    @Mapping(target = "imageCount", expression = "java(product.getImageUrl() != null ? 1 : 0)")
    @Mapping(source = "imageUrl", target = "imageUrl")
    @Mapping(target = "totalQuantity", expression = "java(product.getInventories() != null ? product.getInventories().stream().mapToInt(inv -> inv.getOptQuantity()).sum(): 0)")
    ProductListResponse toListResponse(Product product);

    //상품목록 대분류 추가
    @AfterMapping
    default void setParentCategory(Product product, @MappingTarget ProductListResponse dto) {
        if (product.getCategory() != null && product.getCategory().getParent() != null) {
            dto.setParentCategory(product.getCategory().getParent().getName());
        }
    }

//    @Mapping(source = "productImages", target = "imageUrls", qualifiedByName = "mapImagesToUrls")
    //@Mapping(source = "isVisible", target = "visible")
//    List<ProductResponse> toProductListResponse(List<Product> products);
    @Mapping(source = "imageUrl", target = "imageUrl")

    default Page<ProductListResponse> toProductListResponses(Page<Product> products) {
        return products.map(this::toListResponse);
    }

    // List → ListResponse 메인페이지 활용용도
    default List<ProductListResponse> toProductListResponses(List<Product> products) {
        if (products == null) return Collections.emptyList();
        return products.stream()
                .map(this::toListResponse)
                .collect(Collectors.toList());
    }


    InventoryResponse toInventoryResponse(Inventory inventory);


    //후순위
    // CategoryProduct → CategoryProductResponse
//    default List<CategoryProductResponse> mapCategoryProducts(List<CategoryProduct> categoryProducts) {
//        return categoryProducts.stream()
//                .map(cp -> new CategoryProductResponse(cp.getId(), cp.getCategory().getName()))
//                .collect(Collectors.toList());
//    }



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
