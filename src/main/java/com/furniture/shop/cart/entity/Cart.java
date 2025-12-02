package com.furniture.shop.cart.entity;

import com.furniture.shop.global.common.entity.BaseTimeEntity;
import com.furniture.shop.member.entity.Member;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Builder
@AllArgsConstructor @NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Cart extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cart_id")
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CartItem> items = new ArrayList<>();

    // 생성 메서드
    public Cart(Member member) {
        this.member = member;
    }

    // 장바구니에 아이템 추가
    public void addCartItem(CartItem cartItem) {
        items.add(cartItem);
        cartItem.setCart(this);
    }

    public int calculateTotalPrice() {
        return items.stream()
                .mapToInt(CartItem::getTotalPrice)
                .sum();
    }
    public int calculateTotalCount() {
        return items.stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }


    // 장바구니 비우기 (양방향 정리 포함)
    public void clearItems() {
        for (CartItem item : items) {
            item.removeCart();
        }
        items.clear();
    }
}
