package com.furniture.shop.product.controller;

import com.furniture.shop.category.service.CategoryService;
import com.furniture.shop.product.dto.request.InventoryCreateRequest;
import com.furniture.shop.product.dto.request.ProductCreateRequest;
import com.furniture.shop.product.dto.request.ProductSearchCondition;
import com.furniture.shop.product.dto.response.ProductListResponse;
import com.furniture.shop.product.dto.response.ProductResponse;
import com.furniture.shop.product.entity.Inventory;
import com.furniture.shop.product.entity.Product;
import com.furniture.shop.product.repository.InventoryRepository;
import com.furniture.shop.product.service.InventoryService;
import com.furniture.shop.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/products")
public class ProductAdminController {
    //생성자 주입
    private final ProductService productService;
    private final CategoryService cs;
    private final InventoryService inventoryService;

    /* ============= 상품관리 ============= */
    @GetMapping
    public String getAdminProducts(
            ProductSearchCondition condition,
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.DESC) Pageable pageable,
            Model model
    ) {
        Page<ProductListResponse> products = productService.getAllProducts(condition, pageable);
        model.addAttribute("products", products);
        model.addAttribute("page", pageable);
        return "admin/product/product-list";    // templates/admin/product/product-list.html
    }

    /* ============= 상품등록 폼 ============= */
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        ProductCreateRequest form = new ProductCreateRequest();
        List<InventoryCreateRequest> inventoryForms = new ArrayList<>();
        inventoryForms.add(new InventoryCreateRequest());
        form.setOptions(inventoryForms);

        //model.addAttribute("productCreateRequest", new ProductCreateRequest());
        ProductCreateRequest request = new ProductCreateRequest();
        request.getOptions().add(new InventoryCreateRequest()); // 최소 1행 추가
        model.addAttribute("productCreateRequest", request);

        model.addAttribute("firstCg", cs.firstCategory());
//        model.addAttribute("inventoryName", inventoryService.getInventoryNames());
        System.out.println("---------------11");
        return "admin/product/product-form";
    }

    /* ============= 상품수정 폼 ============= */
    @GetMapping("/{productId}")
    public String editProduct(@PathVariable("productId") Long productId, Model model) {

        Product product = productService.getProductEntity(productId); // 엔티티 가져오기
        ProductCreateRequest temp = new ProductCreateRequest();
        temp.setId(product.getId());
        temp.setName(product.getName());
        temp.setDescription(product.getDescription());
        temp.setPrice(product.getPrice());temp.setIsVisible(product.isVisible()); // 기존 엔티티 값으로 초기화
        temp.setCategory(product.getCategory());
        temp.setParentCategory(product.getCategory().getParent());
        temp.setIsVisible(product.isVisible());

// Inventory 변환
        List<InventoryCreateRequest> options = new ArrayList<>();
        for (Inventory inv : product.getInventories()) {
            InventoryCreateRequest icr = new InventoryCreateRequest();
            icr.setOptionName(inv.getOptionName());
            icr.setOptQuantity(inv.getOptQuantity());
            options.add(icr);
        }
        temp.setOptions(options);

        model.addAttribute("productCreateRequest", temp);
        model.addAttribute("productId", productId);
        model.addAttribute("firstCg", cs.firstCategory());
        model.addAttribute("selectedCategory", product.getCategory().getId());
        model.addAttribute("selectedParentCategory", product.getCategory().getParent().getId());

        return "admin/product/product-form";
    }

//    @GetMapping("/{productId}")
//    public String editProduct(@PathVariable("productId") Long productId, Model model) {
//
//        Product product = productService.updateProduct(productId); // Product 엔티티 가져오기
//        ProductCreateRequest temp = new ProductCreateRequest();
//        temp.setCategory(product.getCategory());
//        temp.setName(product.getName());
//        temp.setDescription(product.getDescription());
//        temp.setPrice(product.getPrice());
//        temp.setParentCategory(product.getCategory());
//
//        // ✅ Inventory 변환
//        List<InventoryCreateRequest> options = new ArrayList<>();
//        for (Inventory inv : product.getInventories()) {
//            InventoryCreateRequest icr = new InventoryCreateRequest();
//            icr.setOptionName(inv.getOptionName());
//            icr.setOptQuantity(inv.getOptQuantity());
//            options.add(icr);
//        }
//        temp.setOptions(options);
//
//        model.addAttribute("productCreateRequest", temp);
//        model.addAttribute("productId", productId);
//        model.addAttribute("firstCg", cs.firstCategory());
//
//        return "admin/product/product-form";
//    }


    /* ============= 상품저장처리 ============= */
    @PostMapping
    public String createProduct(
            ProductCreateRequest request,
            BindingResult bindingResult //서버규칙 준수 확인(@NotBlank 등)
    ) {
        if (bindingResult.hasErrors()) {
            // 유효성 검증 실패 시, 입력 폼으로 다시 이동
            return "admin/product/product-form";
        }
        if (request.getId() != null) {
            // 수정
            productService.updateProduct(request.getId(), request);
        } else {
            // 신규 등록
            productService.createProduct(request);
        }
        return "redirect:/admin/products"; // 등록 후 목록으로 리다이렉트
    }


    /* ============= 상품삭제처리 ============= */
    @PostMapping("/delete")
    public String deleteProduct(@RequestParam("productIds") List<Long> productIds) {

        productIds.forEach(productService::deleteProduct);

        return "redirect:/admin/products";
    }
}