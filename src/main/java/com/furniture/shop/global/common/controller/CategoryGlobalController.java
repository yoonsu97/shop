package com.furniture.shop.global.common.controller;

import com.furniture.shop.category.dto.CategoryTreeResponse;
import com.furniture.shop.category.entity.Category;
import com.furniture.shop.category.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

@ControllerAdvice
@RequiredArgsConstructor
public class CategoryGlobalController {

    private final CategoryService categoryService;

    @ModelAttribute("globalMainCategories")
    public List<Category> globalMainCategories() {
        return categoryService.firstCategory();
    }

    @ModelAttribute("globalCategoryTree")
    public List<CategoryTreeResponse> globalCategoryTree() {
        return categoryService.getCategoryTree();
    }
}
