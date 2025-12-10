package com.furniture.shop.category.dto;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CategoryUpdateRequest {
    @Size(max = 25, message = "소분류 이름은 최대 25자까지 가능합니다.")
    private String name;
    private Long parentId;
    private int sortOrder;
    private boolean visible;
}
