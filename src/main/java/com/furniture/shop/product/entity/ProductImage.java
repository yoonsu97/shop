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
    public ProductImage(String url, int sortOrder){
        this.url = url;
        this.sortOrder = sortOrder;
    }

    //연관편의메서드
    //-- 질문 : setProduct 필요한가? (1상품 1이미지라는 전제)
    public void setProduct(Product product){
        this.product = product;
        if(!product.getProductImages().contains(this)){
            product.getProductImages().add(this);
        }
    }

    //-- 질문 : 이게뭐지............
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ProductImage)) return false;
        ProductImage that = (ProductImage) o;
        return this.id != null && this.id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return 31;
    }
}
