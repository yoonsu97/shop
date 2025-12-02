package com.furniture.shop.product.controller;

import com.furniture.shop.category.entity.Category;
import com.furniture.shop.category.repository.CategoryRepository;
import com.furniture.shop.category.service.CategoryService;
import com.furniture.shop.product.dto.request.ProductCreateRequest;
import com.furniture.shop.product.dto.response.ProductResponse;
import com.furniture.shop.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/products")
public class ProductAdminController {
    //생성자 주입
    private final ProductService productService;
    private final CategoryService categoryService;
    private final CategoryRepository categoryRepository;

    /* ============= 상품관리 ============= */
    @GetMapping
    public String getAdminProducts(Model model) {
        List<ProductResponse> products = productService.getAllProducts();
        model.addAttribute("products", products);
        return "admin/product/product-list";    // templates/admin/product/product-list.html
    }

    /* ============= 상품등록 폼 ============= */
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        //서비스에서 null 조회
        List<Category> roots = categoryRepository.findAllByParentIsNull();

        model.addAttribute("productCreateRequest", new ProductCreateRequest());
        System.out.println("---------------11");
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("roots", roots);
        return "admin/product/product-form";
    }

    /* ============= 상품수정 폼 ============= */
    @GetMapping("/{productId}")
    public String editProduct(@PathVariable Long productId, Model model) {

        ProductResponse dto = productService.getProduct(productId);
        model.addAttribute("product", dto);
        model.addAttribute("productId", productId);

        return "admin/product/product-form";
    }

    /* ============= 상품저장처리 ============= */
    @PostMapping
    public String createProduct(
            @ModelAttribute("productCreateRequest") ProductCreateRequest request,
            BindingResult bindingResult //서버규칙 준수 확인(@NotBlank 등)
    ) {
        if (bindingResult.hasErrors()) {
            // 유효성 검증 실패 시, 입력 폼으로 다시 이동
            return "admin/product/product-form";
        }
        productService.createProduct(request);
        System.out.println("---------------33");
        return "redirect:/admin/products"; // 등록 후 목록으로 리다이렉트
    }

    /* ============= 상품삭제처리 ============= */
    @PostMapping("/delete")
    public String deleteProduct(@PathVariable Long productId) {
        productService.deleteProduct(productId);
        return "redirect:/admin/products";
    }
}