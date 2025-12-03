package com.furniture.shop.product.entity;

import com.furniture.shop.cart.entity.CartItem;
import com.furniture.shop.category.entity.Category;
//import com.furniture.shop.category.entity.CategoryProduct;
import com.furniture.shop.global.common.entity.BaseTimeEntity;
import com.furniture.shop.global.common.entity.SoftDeleteEntity;
import com.furniture.shop.product.dto.request.InventoryCreateRequest;
import com.furniture.shop.review.entity.Review;
import jakarta.annotation.Resource;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product extends SoftDeleteEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String name;

    //1:N:1
//    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
//    private List<CategoryProduct> categoryProducts = new ArrayList<>();

    @Lob //TEXT 타입
    private String description;

    @Column(nullable = false)
    private int price;

    @Column(nullable = false)
    private int totalQuantity;

    @Column(nullable = false)
    private boolean isVisible = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    //1:N
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Inventory> inventories = new ArrayList<>();

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductImage> productImages = new ArrayList<>();

//    @OneToMany(mappedBy = "product", cascade = {CascadeType.PERSIST, CascadeType.MERGE}, orphanRemoval = true)
//    private List<CartItem> cartItems = new ArrayList<>();

    //-- 질문 : review 의 cascade 여부
    @OneToMany(mappedBy = "product", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<Review> reviews = new ArrayList<>();

    public void setCategory(Category category) {
        this.category = category;
    }

    //생성자(명시적 기본값)
    public Product(String name, String description, int price, int totalQuantity){
        this.name = name;
        this.description = description;
        this.price = price;
        this.totalQuantity = totalQuantity;
    }



    public void updateProduct(
            String name, String description, int price, boolean isVisible,
            Category category, List<Inventory> inventories, List<ProductImage> productImages
    ) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.isVisible = isVisible;
        this.category = category;

        // 옵션 갱신
        this.inventories.clear();
        inventories.forEach(this::addInventory);

        // 이미지 갱신
        this.productImages.clear();
        productImages.forEach(this::addProductImage);

        // 총수량 재계산
        recalculateTotalQuantity();
    }



    //재고변경시 업데이트
    //-- 질문 : 옵션별 재고가 업데이트 되는 위치는 어디??
    public void recalculateTotalQuantity() {
        this.totalQuantity = inventories.stream()
                .mapToInt(Inventory::getOptQuantity)
                .sum();
    }


    //연관편의메서드:양방향 연관관계 일관성 유지를 위한 양쪽 값 동시 설정, JPA 연관관계 동기화 보장
//    public void addCategoryProduct(CategoryProduct categoryProduct) {
//        this.categoryProducts.add(categoryProduct);
//        categoryProduct.setProduct(this);
//    }
//    public void removeCategoryProduct(CategoryProduct categoryProduct) {
//        this.categoryProducts.remove(categoryProduct);
//        categoryProduct.setProduct(null);
//    }


    public void addProductImage(ProductImage productImage){
        this.productImages.add(productImage);
        productImage.setProduct(this);
    }
    public void removeProductImage(ProductImage productImage) {
        this.productImages.remove(productImage);
        productImage.setProduct(null);
    }


    public void addInventory(Inventory inventory) {
        this.inventories.add(inventory);
        inventory.setProduct(this);
        recalculateTotalQuantity();
    }
    public void removeInventory(Inventory inventory) {
        this.inventories.remove(inventory);
        inventory.setProduct(null);
        recalculateTotalQuantity();
    }
}
