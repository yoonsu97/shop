package com.furniture.shop.order.entity;

import com.furniture.shop.product.entity.Inventory;
import com.furniture.shop.product.entity.Product;
import com.furniture.shop.product.entity.ProductOption;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "order_item")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_item_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Orders order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inventory_id",nullable = false)
    private Inventory inventory;

    @Column(nullable = false, length = 100)
    private String optionName;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false)
    private int orderPrice;

    // 연관관계 헬퍼 ####### 한번더
    public void assignOrder(Orders order) {
        this.order = order;
    }
    // -----------------------------
    // 생성 메서드
    // -----------------------------
    public static OrderItem createOrderItem(
            Orders orders,
            Product product,
            Inventory inventory,
            int orderPrice,
            int quantity
    ) {
        OrderItem item = new OrderItem();
        item.product = product;
        item.inventory = inventory;
        item.orderPrice = orderPrice;
        item.quantity = quantity;

        // 옵션 이름 저장 (옵션 없으면 null → "기본" 등으로 처리)
        //item.optionName = inventory.getOptionName();    //프로젝트가 무조건 옵션있게 하면 주석풀지않기

        return item;
    }

    // Order ↔ OrderItem 양방향 연결
    public void setOrder(Orders order) {
        this.order = order;
    }

    // -----------------------------
    // 재고 차감 & 복구 로직
    // -----------------------------
    public void decreaseStock() {    //product 설정후 주석 해제
        inventory.decreaseStock(quantity);
    }

    public void restoreStock() {
   //     inventory.increaseStock(quantity);
    }

    // -----------------------------
    // 금액 계산: item 단위 총 비용
    // -----------------------------
    public int getTotalPrice() {
        return orderPrice * quantity;
    }
}
