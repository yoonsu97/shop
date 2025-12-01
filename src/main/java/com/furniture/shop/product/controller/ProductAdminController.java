package com.furniture.shop.product.controller;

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
    /* ============= 상품관리 ============= */
    @GetMapping
    public String getAdminProducts(Model model) {
        System.out.println("---------------11111");
        List<ProductResponse> products = productService.getAllProducts();
        System.out.println("---------------444444444");
        model.addAttribute("products", products);
        System.out.println("---------------444444444");
        return "admin/product/product-list";    // templates/admin/product/product-list.html
    }

    /* ============= 상품등록 폼 ============= */
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("products", new ProductCreateRequest());
        return "admin/product/product-form";
    }

    /* ============= 상품수정 폼 ============= */
    @GetMapping("/{productId}")
    public String editProduct(){
        return "admin/product/product-form";
    }

    /* ============= 상품저장처리 ============= */
    @PostMapping
    public String createProduct(
            @ModelAttribute("products") ProductCreateRequest request,
            BindingResult bindingResult //서버규칙 준수 확인(@NotBlank 등)
    ) {
        if (bindingResult.hasErrors()) {
            // 유효성 검증 실패 시, 입력 폼으로 다시 이동
            return "admin/product/products";
        }
        productService.createProduct(request);
        return "redirect:admin/products"; // 등록 후 목록으로 리다이렉트
    }

    /* ============= 상품삭제처리 ============= */
    @PostMapping("/delete")
    public String deleteProduct(@PathVariable Long productId) {
        productService.deleteProduct(productId);
        return "redirect:admin/products";
    }
}