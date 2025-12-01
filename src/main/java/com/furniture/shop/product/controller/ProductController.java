package com.furniture.shop.product.controller;

import com.furniture.shop.product.dto.request.ProductCreateRequest;
import com.furniture.shop.product.dto.response.ProductResponse;
import com.furniture.shop.product.entity.Product;
import com.furniture.shop.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/products")
public class ProductController {
    //생성자 주입
    private final ProductService productService;

    /* ============= 상품전체보기 ============= */
    @GetMapping("/products")
    public String getAllProducts(
            //@RequestParam(defaultValue = "0") int page,
            //@RequestParam(required = false) String keyword,
            //Pageable pageable,
            Model model) {
        List<ProductResponse> products = productService.getAllProducts();
        model.addAttribute("products", products);
        return "products/list"; // thymeleaf 뷰 경로
    }

    /* ============= 상품상세보기 ============= */
    @GetMapping("/products/{id}")
    public String getProductDetail(@PathVariable Long id, Model model) {
        ProductResponse product = productService.getProduct(id);
        model.addAttribute("product", product);
        return "products/detail"; // thymeleaf 뷰 경로
    }

    /* ============= 상품관리 ============= */
    @GetMapping("/admin/products")
    public String getAdminProducts(Model model) {
        List<ProductResponse> products = productService.getAllProducts();
        model.addAttribute("products", products);
        return "admin/products/list";
    }

    /* ============= 상품등록 폼 ============= */
    @GetMapping("/admin/products/new")
    public String showCreateForm(Model model) {
        model.addAttribute("productForm", new ProductCreateRequest());
        return "admin/products/form";
    }

    /* ============= 상품저장처리 ============= */
    @PostMapping("/admin/products")
    public String createProduct(
            @ModelAttribute("productForm") ProductCreateRequest request,
            BindingResult bindingResult //서버규칙 준수 확인(@NotBlank 등)
    ) {
        if (bindingResult.hasErrors()) {
            // 유효성 검증 실패 시, 입력 폼으로 다시 이동
            return "products/createForm";
        }
        productService.createProduct(request);
        return "redirect:/admin/products"; // 등록 후 목록으로 리다이렉트
    }

    /* ============= 상품삭제처리 ============= */
    @PostMapping("/products/{productId}/delete")
    public String deleteProduct(@PathVariable("productId") Long productId) {
        productService.deleteProduct(productId);
        return "redirect:/admin/products";
    }
}
