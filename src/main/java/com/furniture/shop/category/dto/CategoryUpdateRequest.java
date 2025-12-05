package com.furniture.shop.category.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CategoryUpdateRequest {
    private String name;
    private Long parentId;
    private int sortOrder;
    private boolean Visible;
}
