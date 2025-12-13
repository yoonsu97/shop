package com.furniture.shop.category.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CategoryAdminResponse {

    private Long id;

    private String parentName;        // 대분류명
    private Integer parentSortOrder;  // 대분류 sortOrder

    private String name;             // 소분류명
    private Integer sortOrder;       // 소분류 sortOrder

    private Integer globalOrder;

    private Long productCount;       // 상품 개수
    private boolean visible;
    private LocalDateTime updatedAt;

    public String getOrderLabel() {
        return parentSortOrder + "-" + sortOrder;
    }

}
