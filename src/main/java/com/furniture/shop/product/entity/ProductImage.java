package com.furniture.shop.product.entity;

import com.furniture.shop.category.entity.Category;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import javax.swing.*;

@Entity
@Getter
@NoArgsConstructor
public class ProductImage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //N:1
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false, length = 2048)
    private String url;

    @Column(nullable = false)
    private int sortOrder;

    //생성자
    public ProductImage(Product product, String url, int sortOrder){
        setProduct(product);
        this.url = url;
        this.sortOrder = sortOrder;
    }

    //연관편의메서드
    public void setProduct(Product product){
        this.product = product;
        if(!product.getProductImages().contains(this)){
            product.getProductImages().add(this);
        }
    }
}
