package com.furniture.shop.product.dto.response;

import com.furniture.shop.product.entity.Product;
import com.furniture.shop.product.entity.ProductImage;
import lombok.Getter;

import java.util.List;

@Getter
public class ProductSearchResponse {

    private Long id;
    private String name;
    private int price;
    private String categoryName;
    private List<String> imageUrls;   // 이미지 리스트
    private String thumbnail;         // 대표 이미지

    public ProductSearchResponse(Product p) {
        this.id = p.getId();
        this.name = p.getName();
        this.price = p.getPrice();

        // 카테고리명
        this.categoryName = p.getCategory() != null
                ? p.getCategory().getName()
                : "";

        // 이미지 리스트 생성
        this.imageUrls = p.getProductImages()
                .stream()
                .map(img -> img.getUrl())
                .toList();

        // 대표 이미지 (없으면 기본 이미지)
        this.thumbnail = imageUrls.isEmpty()
                ? "/images/no-image.png"
                : imageUrls.get(0);
    }
}
