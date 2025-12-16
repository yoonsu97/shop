package com.furniture.shop.order.entity;

import com.furniture.shop.global.common.entity.BaseTimeEntity;
import com.furniture.shop.product.entity.Inventory;
import com.furniture.shop.product.entity.Product;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "order_item")
public class OrderItem extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_item_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Orders order;

    private Long cartItemId;
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "product_id", nullable = false)
//    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inventory_id",nullable = false)
    private Inventory inventory;

    @Column(nullable = false)
    private int count;

    @Column(nullable = false)
    private int orderPrice;

//    private int totalPrice;

    // 연관관계 헬퍼 ####### 한번더
    public void assignOrder(Orders order) {
        this.order = order;
    }

    public OrderItem(Inventory inventory, int quantity, int orderPrice) {
        this.inventory = inventory;
        this.count = quantity;
        this.orderPrice = orderPrice;
    }

    public int getTotalPrice() {
        return orderPrice * count;
    }

    public void setCartItemId(Long cartItemId) {
        this.cartItemId = cartItemId;
    }
}
