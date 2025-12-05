package com.furniture.shop.category.controller;

import com.furniture.shop.category.dto.CategoryResponse;
import com.furniture.shop.category.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/categories")
public class categoryAdminController {
    private final CategoryService categoryService;

//    @GetMapping
//    public String getAdminCategories(){
//        List<CategoryResponse> categories = categoryService.findAll();
//    }
}
