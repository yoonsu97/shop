package com.furniture.shop.category.dto;

import com.furniture.shop.category.entity.Category;
import lombok.Getter;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 카테고리 트리 구조(대분류 + 소분류)를 반환하는 DTO
 * 기존 CategoryResponse는 단일 카테고리 응답용으로 유지한다.
 */
@Getter
public class CategoryTreeResponse {

    private Long id;                        // 카테고리 ID
    private String name;                    // 카테고리 이름
    private List<CategoryTreeResponse> children; // 하위 카테고리 리스트

    /**
     * Category 엔티티를 트리형 구조로 변환하는 정적 팩토리 메서드
     */
    public static CategoryTreeResponse from(Category category) {
        CategoryTreeResponse dto = new CategoryTreeResponse();

        dto.id = category.getId();
        dto.name = category.getName();

        // children(자식 카테고리들)을 재귀적으로 DTO 변환
        dto.children = category.getChildren().stream()
                .map(CategoryTreeResponse::from)
                .collect(Collectors.toList());

        return dto;
    }
}
