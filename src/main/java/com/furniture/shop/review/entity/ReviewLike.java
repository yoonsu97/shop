package com.furniture.shop.review.entity;

import com.furniture.shop.category.entity.Category;
import com.furniture.shop.member.entity.Member;
import com.furniture.shop.product.entity.Product;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor
public class ReviewLike {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "review_id", nullable = false)
    private Review review;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    public ReviewLike(Review review, Member member){
        this.review = review;
        this.member = member;
    }
    public void setReview(Review review) {
        this.review = review;
        if (review != null && !review.getReviewLikes().contains(this)) {
            review.getReviewLikes().add(this);
        }
    }
}
