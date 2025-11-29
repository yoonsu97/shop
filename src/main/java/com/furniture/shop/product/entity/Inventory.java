package com.furniture.shop.product.entity;

import com.furniture.shop.category.entity.Category;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //N:1
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    private String optionName;

    //null? 0??
    private int optQuantity;




    //도메인메서드
    //재고감소
    public void decreaseStock(int orderQuantity){
        int restStock = this.optQuantity - orderQuantity;
        if(restStock <0){
            //재고없음
            product.changeTotalQuantity(restStock);
        }
        this.optQuantity = restStock;
    }

    //재고증가
    public void increaseStock(int orderQuantity){
        int restStock = this.optQuantity + orderQuantity;
        this.optQuantity = restStock;
    }


    // 연관 편의 메서드
    public void setProduct(Product product) {
        this.product = product;
        if (!product.getInventories().contains(this)) {
            product.getInventories().add(this);
        }
    }
}
