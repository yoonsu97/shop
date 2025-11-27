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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    private Product product;

    @Column(nullable = false)
    private int optionName;

    private int optQuantity;


    //도메인메서드
    //재고감소
    public void decreaseStock(int orderQuantity){
        int restStock = this.optQuantity - orderQuantity;
        if(restStock <0){
            //재고없음
        }
        this.optQuantity = restStock;

//        if(this.stockQuantity == 0){
//            this.status = Product.ProductStatus.SOLDOUT;
//        }
    }

    //재고증가
}
