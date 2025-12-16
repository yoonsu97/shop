package com.furniture.shop.category.controller;

import com.furniture.shop.category.entity.Category;
import com.furniture.shop.category.service.CategoryService;
import com.furniture.shop.product.dto.request.ProductSearchCondition;
import com.furniture.shop.product.dto.response.ProductListResponse;
import com.furniture.shop.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/categories")
public class CategoryViewController {
    // TODO(UX): 상품이 0개인 카테고리를
    // 사용자 네비에 노출할지 여부 정책 재검토 필요


    private final CategoryService categoryService;
    private final ProductService productService;

    /* ============= 카테고리별 상품 리스트 ============= */
    @GetMapping("/{categoryId}/products")
    public String categoryProducts(
            @PathVariable Long categoryId,
            @PageableDefault(size = 20) Pageable pageable,
            @RequestParam(defaultValue = "latest") String sort,
            Model model
    ) {
        // 현재 카테고리 조회
        Category current = categoryService.getCategory(categoryId);

        if (!current.isVisible()) {
            return "redirect:/products";   // 숨김 카테고리 접근 시 상품 전체 노출 방지
        }
        model.addAttribute("currentCategory", current);
        model.addAttribute("parentCategory", current.getParent());

        // 대분류 목록
        model.addAttribute("globalMainCategories", categoryService.getVisibleMainCategories());

        // 상품 필터 조건 생성
        ProductSearchCondition condition = new ProductSearchCondition();
        condition.setSort(sort);

        // =============== 핵심 로직: 대분류 / 소분류 구분 ===============
        if (current.getParent() == null) {
            //  대분류 → 모든 visible 소분류 ID 수집
            List<Long> childIds = categoryService.getVisibleChildren(categoryId)
                    .stream()
                    .map(Category::getId)
                    .toList();

            // 소분류 탭 표시 (상품 유무와 관계없이 항상 노출)
            model.addAttribute("subCategories",
                    categoryService.getVisibleChildren(categoryId));

            if (childIds.isEmpty()) {
                // 클릭한 대분류의 소분류가 하나도 visible하지 않으면 상품 없음
                model.addAttribute("products", Page.empty(pageable));

                // 네비 기준 값은 반드시 세팅
                model.addAttribute("selectedCategoryId", categoryId);
                model.addAttribute("sort", sort);

                // 상품 조회 로직을 타지 않도록 여기서 종료
                return "category/category-list";
            }

            condition.setCategoryIds(childIds);

        } else {
            // 소분류 → 자기 자신만 검색
            condition.setCategoryId(categoryId);

            // 형제 소분류들 표시
            model.addAttribute("subCategories",
                    categoryService.getVisibleChildren(current.getParent().getId()));
        }
        // ================================================================

        Page<ProductListResponse> products =
                productService.getAllProducts(null, condition, pageable);

        model.addAttribute("products", products);
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("sort", sort);

        return "category/category-list";
    }

    /* ============= 기존 경로 유지용 redirect ============= */
    @GetMapping("/{categoryId}")
    public String categoryRedirect(@PathVariable Long categoryId) {
        return "redirect:/categories/" + categoryId + "/products";
    }


}
