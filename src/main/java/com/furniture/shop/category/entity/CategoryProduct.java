//package com.furniture.shop.category.entity;
//
//import com.furniture.shop.product.entity.Product;
//import jakarta.persistence.*;
//import lombok.Getter;
//import lombok.NoArgsConstructor;
//
//@Entity
//@Getter
//@NoArgsConstructor
//public class CategoryProduct {
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "category_id", nullable = false)
//    private Category category;
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "product_id", nullable = false)
//    private Product product;


//    public CategoryProduct(Category category, Product product){
////        this.category = category;
////        this.product = product;
//        setCategory(category);
//        setProduct(product);
//    }

    // 연관 편의 메서드
//    public void setCategory(Category category){
//        this.category = category;
//        if(!category.getCategoryProducts().contains(this)){
//            category.getCategoryProducts().add(this);
//        }
//    }
//
//    public void setProduct(Product product){
//        this.product = product;
//        if(!product.getCategoryProducts().contains(this)){
//            product.getCategoryProducts().add(this);
//        }
//    }
//}
