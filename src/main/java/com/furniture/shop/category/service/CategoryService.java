package com.furniture.shop.category.service;

import com.furniture.shop.category.dto.CategoryResponse;
import com.furniture.shop.category.entity.Category;
import com.furniture.shop.category.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

    public List<CategoryResponse> findById(Long id) {
        List<Category> children = categoryRepository.findAllByParentId(id);
        List<CategoryResponse> dtos = children.stream()
                .map(CategoryResponse::from)
                .collect(Collectors.toList());
        return dtos;
    }

    public List<Category> firstCategory () {
        return  categoryRepository.findAllByParentIsNull();
    }


}
