package com.furniture.shop.mainBoard;

import com.furniture.shop.category.service.CategoryService;
import com.furniture.shop.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class MainPageController {
    private final CategoryService categoryService;
    private final ProductService productService;


    @GetMapping("/")
    public String home(Model model) {

        // 전역 네비용 대분류
        model.addAttribute("globalMainCategories",
                categoryService.getVisibleMainCategories());

        // 베스트 상품 (인기순 4개)
        model.addAttribute("bestProducts",
                productService.findBestProducts(4));

        // 신상품 (최신순 4개)
        model.addAttribute("newProducts",
                productService.findNewProducts(4));

        return "main";
    }
//
//    private final ProductService productService;
//    private final CategoryService categoryService;
//
//    @GetMapping("/")
//    public String homePage(
//            @RequestParam(required = false) String keyword,
//            @RequestParam(required = false) Long categoryId,
//            Model model
//    ) {
//
//        // 🔹 카테고리 데이터
//        model.addAttribute("mainCategories", categoryService.getMainCategories());
//        model.addAttribute("subCategories", categoryService.getAllSubCategories());
//
//        // 🔹 배너 이미지 랜덤 채우기
//        model.addAttribute("mainBanner", productService.getRandomBanner());
//        model.addAttribute("midBanners", productService.getRandomBannerList(2));
//        model.addAttribute("smallBanners", productService.getRandomBannerList(4));
//
//        // 🔹 검색 or 카테고리 선택 시
//        model.addAttribute("products", productService.search(keyword, categoryId));
//        model.addAttribute("keyword", keyword);
//
//        // 🔹 베스트 상품(또는 랜덤 10개)
//        model.addAttribute("bestProducts", productService.getRandomProducts(10));
//
//        return "main/home"; // templates/main/home.html
//    }
}
