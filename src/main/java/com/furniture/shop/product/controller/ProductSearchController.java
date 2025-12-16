package com.furniture.shop.product.controller;

import com.furniture.shop.category.service.CategoryService;
import com.furniture.shop.product.dto.request.ProductSearchCondition;
import com.furniture.shop.product.dto.response.ProductSearchResponse;
import com.furniture.shop.product.service.ProductSearchService;
import com.furniture.shop.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
@RequestMapping("/products/search")
public class ProductSearchController {

    private final ProductSearchService productSearchService;
    private final CategoryService categoryService;

    @GetMapping
    public String search(
            @AuthenticationPrincipal CustomUserDetails customUserDetails,
            ProductSearchCondition condition,
                         @PageableDefault(size = 20) Pageable pageable,
                         Model model) {

        Page<ProductSearchResponse> products =
                productSearchService.searchProducts(customUserDetails, condition, pageable);

        model.addAttribute("globalMainCategories", categoryService.getVisibleMainCategories());
        model.addAttribute("products", products.getContent()); // 리스트만 넣기
        model.addAttribute("page", products); // 페이징 정보 별도로 넣기
        model.addAttribute("keyword", condition.getKeyword());
        model.addAttribute("sort", condition.getSort());

        // 페이징 URL용
        model.addAttribute("pageUrl",
                "/products/search?keyword=" + condition.getKeyword()
                        + (condition.getSort() != null ? "&sort=" + condition.getSort() : "")
        );

        return "product/search";
    }

}
