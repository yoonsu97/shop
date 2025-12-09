package com.furniture.shop.category.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CategoryCreateRequest {

    private String name;
    private Long parentId;   // null이면 대분류

    private boolean visible = true;
    private String mainCategoryName;
}
