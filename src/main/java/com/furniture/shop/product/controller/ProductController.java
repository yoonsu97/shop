package com.furniture.shop.product.controller;

import com.furniture.shop.category.service.CategoryService;
import com.furniture.shop.product.dto.request.ProductCreateRequest;
import com.furniture.shop.product.dto.request.ProductSearchCondition;
import com.furniture.shop.product.dto.response.ProductListResponse;
import com.furniture.shop.product.dto.response.ProductResponse;
import com.furniture.shop.product.service.ProductService;
import com.furniture.shop.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
    private final CategoryService categoryService;

    /* ============= 상품전체보기 ============= */
    @GetMapping
    public String getAllProducts(@AuthenticationPrincipal CustomUserDetails customUserDetails,
                                 ProductSearchCondition condition,
                                 @RequestParam(defaultValue = "latest") String sort,
                                 @PageableDefault(size = 20) Pageable pageable,
                                 Model model) {

        // 대분류 목록
        model.addAttribute("globalMainCategories", categoryService.getVisibleMainCategories());

        // 전체 보기 = 소분류 없음
        model.addAttribute("subCategories", null);
        model.addAttribute("selectedCategoryId", null);

        condition.setSort(sort);

        Page<ProductListResponse> products =
                productService.getAllProducts(customUserDetails, condition, pageable);

        model.addAttribute("products", products);
        model.addAttribute("pageUrl", "/products");
        model.addAttribute("sort", sort);

        return "product/product-list";
    }

    /* ============= 상품상세보기 ============= */
    @GetMapping("/{id}")
    public String getProductDetail(@AuthenticationPrincipal CustomUserDetails customUserDetails, @PathVariable Long id, Model model) {
        ProductResponse product = productService.getProductEntity(customUserDetails, id);
        model.addAttribute("globalMainCategories", categoryService.getVisibleMainCategories());
        model.addAttribute("product", product);
        return "product/product-detail"; // thymeleaf 뷰 경로
    }
}
