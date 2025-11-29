package com.furniture.shop.category.dto;

import com.furniture.shop.category.entity.CategoryProduct;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CategoryProductResponse {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    //생성자
    public CategoryProductResponse(CategoryProduct categoryProduct){
        this.id = categoryProduct.getId();
        this.name = categoryProduct.getCategory().getName();
    }
}