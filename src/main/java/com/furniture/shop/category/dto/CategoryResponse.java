package com.furniture.shop.category.dto;

import com.furniture.shop.category.entity.Category;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class CategoryResponse {

    private Long id;
    private String name;

    public static CategoryResponse from(Category category){
        return new CategoryResponse(category.getId(), category.getName());
    }

}
