package com.furniture.shop.product.controller;

import com.furniture.shop.product.dto.request.ProductCreateRequest;
import com.furniture.shop.product.dto.request.ProductSearchCondition;
import com.furniture.shop.product.dto.response.ProductListResponse;
import com.furniture.shop.product.dto.response.ProductResponse;
import com.furniture.shop.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/products")
public class ProductController {
    //생성자 주입
    private final ProductService productService;

    /* ============= 상품전체보기 ============= */
    @GetMapping
    public String getAllProducts(
            ProductSearchCondition condition,
            @PageableDefault(size = 20) Pageable pageable,
            Model model) {
        Page<ProductListResponse> products = productService.getAllProducts(condition, pageable);
        model.addAttribute("products", products);
        return "product/product-list"; // thymeleaf 뷰 경로
    }

    /* ============= 상품상세보기 ============= */
    @GetMapping("/{id}")
    public String getProductDetail(@PathVariable Long id, Model model) {
        ProductResponse product = productService.getProduct(id);
        model.addAttribute("product", product);
        return "product/product-detail"; // thymeleaf 뷰 경로
    }
}
