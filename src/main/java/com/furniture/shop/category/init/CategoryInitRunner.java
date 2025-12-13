package com.furniture.shop.category.init;

import com.furniture.shop.category.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class CategoryInitRunner implements CommandLineRunner {

    private final CategoryService categoryService;

    @Override
    public void run(String... args) {
        System.out.println("🔥 CategoryInitRunner 실행됨");
        categoryService.reorderGlobalOrder();
    }
}

