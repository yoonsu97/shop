package com.furniture.shop.review.entity;

import com.furniture.shop.product.entity.Product;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor
public class ReviewImage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //N:1
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "review_id", nullable = false)
    private Review review;

    @Column(nullable = false, length = 2048)
    private String url;

    //생성자
    public ReviewImage(Review review,  String url) {
        setReview(review);
        this.url = url;
    }

    //연관편의메서드
    public void setReview(Review review){
        this.review = review;
        if(!review.getReviewImages().contains(this)){
            review.getReviewImages().add(this);
        }
    }
}
