package com.furniture.shop.category.controller;

import com.furniture.shop.category.dto.CategoryAdminResponse;
import com.furniture.shop.category.dto.CategoryCreateRequest;
import com.furniture.shop.category.dto.CategoryUpdateRequest;
import com.furniture.shop.category.entity.Category;
import com.furniture.shop.category.repository.CategoryRepository;
import com.furniture.shop.category.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/categories")
public class CategoryAdminController {
    private final CategoryService categoryService;
    private final CategoryRepository categoryRepository;

    // 리스트
    @GetMapping
    public String getAdminCategories(
            Model model,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword
    ) {

        Pageable pageable = PageRequest.of(page, size);

        Page<CategoryAdminResponse> categoryPage =
                (keyword == null || keyword.isBlank())
                        ? categoryService.findAdminCategoryList(pageable)
                        : categoryService.searchAdminCategories(keyword, pageable);

        model.addAttribute("page", categoryPage);
        model.addAttribute("pageUrl", "/admin/categories");
        model.addAttribute("keyword", keyword);

        return "admin/product/category/admin-category-list";
    }


    // 등록 폼
    @GetMapping("/new")
    public String newCategoryForm(Model model) {
        model.addAttribute("categoryRequest", new CategoryCreateRequest());
        model.addAttribute("parents", categoryService.firstCategory());
        return "admin/product/category/admin-category-form";
    }

    // 등록 처리
    @PostMapping
    public String createCategory(@ModelAttribute CategoryCreateRequest request,
                                 RedirectAttributes redirectAttributes) {
        try {
            categoryService.create(request);
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/admin/categories/new";
        }

        return "redirect:/admin/categories";
    }

    // 수정 폼
    @GetMapping("/{id}/edit")
    public String editCategory(@PathVariable Long id, Model model) {

        Category category = categoryService.getCategory(id);

        CategoryUpdateRequest dto = new CategoryUpdateRequest();
        dto.setName(category.getName());
        dto.setParentId(category.getParent() != null ? category.getParent().getId() : null);
        dto.setSortOrder(category.getSortOrder());
        dto.setVisible(category.isVisible());

        model.addAttribute("categoryId", id);
        model.addAttribute("categoryRequest", dto);

        // 대분류 리스트
        model.addAttribute("parents", categoryService.firstCategory());

        // 선택된 대분류의 소분류 리스트
        Long parentId = (category.getParent() != null) ? category.getParent().getId() : null;
        if (parentId != null) {
            model.addAttribute("children", categoryService.findChildren(parentId));
        } else {
            model.addAttribute("children", List.of()); // 대분류면 소분류 없음
        }

        return "admin/product/category/admin-category-form";
    }

    // 수정 처리
    @PutMapping("/{id}")
    public String updateCategory(@PathVariable Long id,
                                 @ModelAttribute CategoryUpdateRequest request,
                                 RedirectAttributes redirectAttributes) {
        try {
            categoryService.update(id, request);
            redirectAttributes.addFlashAttribute("successMessage", "카테고리가 수정되었습니다.");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/admin/categories/" + id + "/edit";
        }

        return "redirect:/admin/categories";
    }

    // 개별 삭제
    @DeleteMapping("/{id}")
    @ResponseBody
    public ResponseEntity<String> deleteCategory(@PathVariable Long id) {
        try {
            categoryService.delete(id);
            return ResponseEntity.ok("카테고리가 삭제되었습니다.");
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body("해당 카테고리에 연결된 상품이 있어 삭제할 수 없습니다.");
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("카테고리 삭제 중 오류가 발생했습니다.");
        }
    }

    // ======= 일괄 처리 (AJAX) =======

    @PostMapping("/bulk-delete")
    @ResponseBody
    public ResponseEntity<String> bulkDelete(@RequestBody List<Long> ids) {
        try {
            categoryService.bulkDelete(ids);
            return ResponseEntity.ok("선택한 카테고리가 삭제되었습니다.");
        } catch (DataIntegrityViolationException e) {
            // 상품이 묶여 있어서 삭제 불가
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body("상품이 등록된 카테고리는 삭제할 수 없습니다.");
        }
    } // 일괄 삭제


    @PostMapping("/bulk-disable")
    @ResponseBody
    public ResponseEntity<String> bulkDisable(@RequestBody List<Long> ids) {
        categoryService.bulkDisableWithChildren(ids);
        return ResponseEntity.ok("선택한 카테고리를 미사용 처리했습니다."); // 자식까지 미사용 처리
    } // flush 자동


    @PostMapping("/bulk-enable")
    @ResponseBody
    public ResponseEntity<String> bulkEnable(@RequestBody List<Long> ids) {
        categoryService.bulkEnableWithChildren(ids); // 자식까지 사용 처리
        return ResponseEntity.ok("선택한 카테고리를 사용 처리했습니다.");
    } // 일괄 사용

}
