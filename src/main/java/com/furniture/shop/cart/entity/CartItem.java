package com.furniture.shop.cart.entity;

import com.furniture.shop.product.entity.Inventory;
import com.furniture.shop.product.entity.Product;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cart_item_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cart_id", nullable = false)
    private Cart cart;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inventory_id", nullable = false)
    private Inventory inventory;

    // 옵션 이름 저장 (주문과 동일한 구조)
    @Column(nullable = false, length = 100)
    private String optionName;

    // 수량
    @Column(nullable = false)
    private int quantity;

    // 가격 (담았을 당시 가격 or 현재 상품 가격)
    @Column(nullable = false)
    private int price;

    public void setCart(Cart cart) { //위에서 ManyToOne 해서 매핑하는데 왜 여기서 또 연관관계 매핑을할까
        this.cart = cart;
    }

    public void removeCart() {
        this.cart = null;
    }

    // 생성 메서드
    public static CartItem createCartItem(Product product, Inventory inventory, int quantity, int price) {
        CartItem item = new CartItem();
        item.product = product;
        item.inventory = inventory;
//        item.optionName = inventory.getOptionName(); //옵션명 저장
        item.quantity = quantity;
        item.price = price;

        return item;
    }
    public int getTotalPrice() {
        return price * quantity;
    }

    // 수량 증가/감소
    public void updateQuantity(int quantity) {
        this.quantity = quantity;
    }
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "product_id")
//    private Product product;
}
