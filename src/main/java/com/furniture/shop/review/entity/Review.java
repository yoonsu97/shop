package com.furniture.shop.review.entity;

import com.furniture.shop.member.entity.Member;
import com.furniture.shop.order.entity.OrderItem;
import com.furniture.shop.product.entity.Product;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor
public class Review {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //N:1
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    private int rating;

    //N:1
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Lob
    @Column(nullable = false)
    private String content;

    // 1:1
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "option_name", nullable = false)
    private OrderItem orderItem;


    //생성자
    public Review(Product product, Member member, OrderItem orderItem, int rating, String content) {
        this.product = product;
        this.member = member;
        this.orderItem = orderItem;
        this.rating = rating;
        this.content = content;
    }


    //연관편의메서드
    public void setProduct(Product product) {
        this.product = product;
        if (!product.getReviews().contains(this)) {
            product.getReviews().add(this);
        }
    }
}
