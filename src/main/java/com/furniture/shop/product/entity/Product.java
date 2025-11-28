package com.furniture.shop.product.entity;

import com.furniture.shop.cart.entity.CartItem;
import com.furniture.shop.category.entity.Category;
import com.furniture.shop.category.entity.CategoryProduct;
import com.furniture.shop.global.common.entity.BaseTimeEntity;
import com.furniture.shop.global.common.entity.SoftDeleteEntity;
import com.furniture.shop.review.entity.Review;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@NoArgsConstructor
public class Product extends SoftDeleteEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String name;

    //1:N:1
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CategoryProduct> categoryProducts = new ArrayList<>();

    @Lob //TEXT 타입
    private String description;

    @Column(nullable = false)
    private int price;

    @Column(nullable = false)
    private int totalQuantity;

    @Column(nullable = false)
    private boolean isVisible = true;

    //1:N
    @OneToMany(mappedBy = "product", cascade = {CascadeType.PERSIST, CascadeType.MERGE}, orphanRemoval = true)
    private List<Inventory> inventories = new ArrayList<>();

    @OneToMany(mappedBy = "product", cascade = {CascadeType.PERSIST, CascadeType.MERGE}, orphanRemoval = true)
    private List<ProductImage> productImages = new ArrayList<>();

//    @OneToMany(mappedBy = "product", cascade = {CascadeType.PERSIST, CascadeType.MERGE}, orphanRemoval = true)
//    private List<CartItem> cartItems = new ArrayList<>();

    @OneToMany(mappedBy = "product", cascade = {CascadeType.PERSIST, CascadeType.MERGE}, orphanRemoval = true)
    private List<Review> reviews = new ArrayList<>();


    //생성자(명시적 기본값)
    public Product(String name, String description, int price, int totalQuantity){
        this.name = name;
        this.description = description;
        this.price = price;
        this.totalQuantity = totalQuantity;
    }

    //품절여부
    public void changeTotalQuantity(int newOptTotal){
        this.totalQuantity = newOptTotal;

//        if(this.totalQuantity == 0){
//            //상품리스트에 품절로 보이기 -> 프론트???
//        }
    }



    //연관편의메서드
    public void addCategoryProduct(CategoryProduct categoryProduct) {
        this.categoryProducts.add(categoryProduct);
        categoryProduct.setProduct(this);
    }
    public void removeCategoryProduct(CategoryProduct categoryProduct) {
        this.categoryProducts.remove(categoryProduct);
        categoryProduct.setProduct(null);
    }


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
    }
}
