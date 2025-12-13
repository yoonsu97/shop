package com.furniture.shop.product.controller;

import com.furniture.shop.category.service.CategoryService;
import com.furniture.shop.product.dto.request.InventoryCreateRequest;
import com.furniture.shop.product.dto.request.ProductCreateRequest;
import com.furniture.shop.product.dto.request.ProductSearchCondition;
import com.furniture.shop.product.dto.response.InventoryResponse;
import com.furniture.shop.product.dto.response.ProductListResponse;
import com.furniture.shop.product.dto.response.ProductResponse;
import com.furniture.shop.product.entity.Inventory;
import com.furniture.shop.product.entity.Product;
import com.furniture.shop.product.repository.InventoryRepository;
import com.furniture.shop.product.service.InventoryService;
import com.furniture.shop.product.service.ProductService;
import com.furniture.shop.security.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/products")
public class ProductAdminController {
    //생성자 주입
    private final ProductService productService;
    private final CategoryService categoryService;
    private final InventoryService inventoryService;

    /* ============= 상품관리(목록) ============= */
    @GetMapping
    public String getAdminProducts(
            @AuthenticationPrincipal CustomUserDetails customUserDetails,
            ProductSearchCondition condition,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            Model model
    ) {
        Page<ProductListResponse> products = productService.getAllProducts(customUserDetails, condition, pageable);
        model.addAttribute("products", products);
        model.addAttribute("page", pageable);
        return "admin/product/product-list";    // templates/admin/product/product-list.html
    }

    /* ============= 상품등록 폼 ============= */
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        ProductCreateRequest newProductForm = new ProductCreateRequest();
        newProductForm.getOptions().add(new InventoryCreateRequest()); // 최소 1행 추가

        // 1. th:object="${productCreateRequest}" 를 위해 추가
        model.addAttribute("productCreateRequest", newProductForm);

        // ⭐ 2. th:if="${request.deletedAt != null}" 오류 해결을 위해 추가
        // 템플릿에서 'request' 이름으로 참조되는 객체를 모델에 추가합니다.
        model.addAttribute("request", newProductForm);
        model.addAttribute("firstCg", categoryService.firstCategory());
        return "admin/product/product-form";
    }

    /* ============= 상품수정 폼 ============= */
    @GetMapping("/{productId}")
    public String editProduct(
            @AuthenticationPrincipal CustomUserDetails customUserDetails,
            @PathVariable("productId") Long productId,
            Model model) {

        ProductResponse product = productService.getProductEntity(customUserDetails, productId); // 엔티티 가져오기
        ProductCreateRequest temp = new ProductCreateRequest();
            temp.setId(product.getId());
            temp.setName(product.getName());
            temp.setDescription(product.getDescription());
            temp.setPrice(product.getPrice());
    //        temp.setIsVisible(product.isVisible()); // 기존 엔티티 값으로 초기화
            temp.setIsVisible(product.getIsVisible());
            temp.setCategory(product.getCategory());
            temp.setParentCategory(product.getCategory().getParent());
    //        temp.setIsVisible(product.isVisible());
            temp.setImageUrl(product.getImageUrl());


        // Inventory 변환
        List<InventoryCreateRequest> options = new ArrayList<>();
        for (InventoryResponse inv : product.getInventories()) {
            InventoryCreateRequest icr = new InventoryCreateRequest();
            icr.setOptionName(inv.getOptionName());
            icr.setOptQuantity(inv.getOptQuantity());
            options.add(icr);
        }
        temp.setOptions(options);

        model.addAttribute("request", product);
        model.addAttribute("productCreateRequest", temp);
        model.addAttribute("productId", productId);
        model.addAttribute("firstCg", categoryService.firstCategory());
        model.addAttribute("selectedCategory", product.getCategory().getId());
        model.addAttribute("selectedParentCategory", product.getCategory().getParent().getId());
        model.addAttribute("productInventory", product.getInventories());

        return "admin/product/product-form";
    }

    /* ============= 상품저장처리 ============= */
    @PostMapping
    public String createProduct(
            @RequestParam(required = false) MultipartFile image,
            @Valid @ModelAttribute ProductCreateRequest request,
            BindingResult bindingResult, // @Valid 바로 뒤에 BindingResult가 와야 ERROR 발생 안함 / 서버규칙 준수 확인(@NotBlank 등)
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("request", request); // 템플릿 안전
            model.addAttribute("productCreateRequest", request);
            model.addAttribute("firstCg", categoryService.firstCategory());

            // 수정 화면에서 validation 실패한 경우를 대비
            if (request.getId() != null) {
                model.addAttribute("productId", request.getId());
            }

            // 유효성 검증 실패 시, 입력 폼으로 다시 이동
            return "admin/product/product-form";
        }
        if (request.getId() != null) {
            // 수정
            productService.updateProduct(request.getId(), image, request);
        } else {
            // 신규 등록
            productService.createProduct(image, request);
        }
        return "redirect:/admin/products"; // 등록 후 목록으로 리다이렉트
    }


    /* ============= 상품삭제처리 ============= */
    @PostMapping("/delete")
    public String deleteProduct(@RequestParam("productIds") List<Long> productIds) {

        productIds.forEach(productService::deleteProduct);

        return "redirect:/admin/products";
    }

    /* ============= 삭제상품 복구 ============= */
    @PostMapping(value = "/{productId}/restore") // 또는 @GetMapping을 사용해도 되지만, 상태 변경은 POST 권장
    public String restoreProduct(@PathVariable Long productId) {
        productService.restoreProduct(productId);

        // 복구 후 해당상품 상세 페이지로 리다이렉트
        return "redirect:/admin/products/{productId}";
    }
}