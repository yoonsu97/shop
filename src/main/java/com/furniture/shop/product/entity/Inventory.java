package com.furniture.shop.product.entity;

import com.furniture.shop.category.entity.Category;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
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

//    @Setter
    @Column(nullable = false)
    private int optQuantity;


    // 생성자
    public Inventory(Product product, String optionName, int optQuantity) {
        this.product = product;
        this.optionName = optionName;
        this.optQuantity = optQuantity;
    }



    //도메인메서드
    //재고감소
    public void decreaseStock(int orderQuantity) {
        if (orderQuantity > this.optQuantity) {
            throw new IllegalArgumentException("재고 부족");
        }
        this.optQuantity -= orderQuantity;
        product.recalculateTotalQuantity(); //상품전체재고 업데이트
    }

    //재고증가
    public void increaseStock(int orderQuantity){
        this.optQuantity += orderQuantity;
        product.recalculateTotalQuantity(); //상품전체재고 업데이트
    }

    // 연관 편의 메서드
    //-- 질문 : 외부에서 setProduct()를 직접 호출시 Product.inventories에 중복 삽입될 가능성으로 제거하라는데 제거해야하는지??
    public void setProduct(Product product) {
        this.product = product;
//        if (!product.getInventories().contains(this)) {
//            product.getInventories().add(this);
//        }
    }
}
