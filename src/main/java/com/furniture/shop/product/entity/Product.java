package com.furniture.shop.product.entity;

import com.furniture.shop.category.entity.Category;
import com.furniture.shop.global.common.entity.BaseTimeEntity;
import com.furniture.shop.global.common.entity.SoftDeleteEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor
public class Product extends SoftDeleteEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    //ManyToOne의 one에 거는요소
    private Long id;

    @Column(nullable = false, length = 255)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    private Category category;

    @Lob //TEXT 타입
    private String description;

    @Column(nullable = false)
    private int price;

//    public enum ProductStatus {DRAFT, ACTIVE, INACTIVE, SOLDOUT}
//    @Enumerated(EnumType.STRING)
//    @Column(nullable = false)
//    private ProductStatus status;

    @Column(nullable = false)
    private int totalQuantity;

    @Column(nullable = false)
    private boolean isVisible = true;

    //생성자(명시적 기본값)
    public Product(String name, Category category, String description, int price){
        this.name = name;
        this.category = category;
        this.description = description;
        this.price = price;
//        this.status = ProductStatus.ACTIVE;
        this.isVisible = true;
    }

    //품절여부
    public void changeTotalQuantity(int newTotal){
        this.totalQuantity = newTotal;

    }
}
