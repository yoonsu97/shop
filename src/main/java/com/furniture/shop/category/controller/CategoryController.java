package com.furniture.shop.category.controller;

import com.furniture.shop.category.dto.CategoryResponse;
import com.furniture.shop.category.dto.CategoryTreeResponse;
import com.furniture.shop.category.entity.Category;
import com.furniture.shop.category.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    // 특정 parentId 의 자식 카테고리만 조회 (소분류)
    @GetMapping("/{parentId}/children")
    public ResponseEntity<List<CategoryResponse>> getChildCategories(@PathVariable Long parentId){
        List<CategoryResponse> children = categoryService.findById(parentId);

        return ResponseEntity.ok(children);
    }

    // 전체 카테고리 트리 조회 (대분류 + 소분류)
    @GetMapping("/tree")
    public ResponseEntity<List<CategoryTreeResponse>> getCategoryTree() {
        return ResponseEntity.ok(categoryService.getCategoryTree());
    }
}
