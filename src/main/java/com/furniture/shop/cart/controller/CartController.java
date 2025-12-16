package com.furniture.shop.cart.controller;

import com.furniture.shop.cart.dto.CartResponse;
import com.furniture.shop.cart.service.CartService;
import com.furniture.shop.category.service.CategoryService;
import com.furniture.shop.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;
    private final CategoryService categoryService;

    @GetMapping
    public String cartPage(
            @AuthenticationPrincipal CustomUserDetails user,
            Model model
    ) {
        // 전역 네비용 대분류
        model.addAttribute("globalMainCategories",
                categoryService.getVisibleMainCategories());

        if (user == null) {
            return "redirect:/login";
        }
        Long memberId = user.getMember().getId();
        CartResponse cartResponse = cartService.getCartResponse(memberId);
        model.addAttribute("cart", cartResponse);
        model.addAttribute("subCategories", null);
        model.addAttribute("selectedCategoryId", null);
        // 장바구니 페이지 (너가 만들 파일 경로에 따라 수정)
        return "cart/cart";
    }
    @PostMapping("/order")
    public String orderSelected(@RequestParam("itemIds") String itemIds) {

        // itemIds = "3,5,9"
        return "redirect:/orders/new?itemIds=" + itemIds;
    }
    // 삭제
    @DeleteMapping("/{cartItemId}")
    public String deleteItem(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long cartItemId
    ) {
        cartService.removeItem(user.getMember().getId(), cartItemId);
        return "redirect:/cart";
    }

    // 수량 변경
    @PostMapping("/{cartItemId}/quantity")
    public String updateQuantity(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long cartItemId,
            @RequestParam int quantity
    ) {
        cartService.updateQuantity(user.getMember().getId(), cartItemId, quantity);
        return "redirect:/cart";
    }

    // 선택 삭제
    @PostMapping("/delete-selected")
    public String deleteSelected(
            @AuthenticationPrincipal CustomUserDetails user,
            @RequestParam("itemIds") List<Long> itemIds
    ) {
        cartService.removeSelectedItems(user.getMember().getId(), itemIds);
        return "redirect:/cart";
    }

    // 선택 주문하기
    @PostMapping("/order2")
    public String orderSelected(
            @RequestParam("itemIds") List<Long> itemIds,
            Model model
    ) {
        model.addAttribute("selectedIds", itemIds);
        return "redirect:/orders/cart";   // 👉 주문서 페이지로 이동시키는 너의 경로로 변경
    }
    @PostMapping("/add")
    public String addToCart(
            @RequestParam Long inventoryId,
            @RequestParam int quantity,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        if (user == null) {
            return "redirect:/login";
        }
        cartService.addToCart(user.getMember().getId(), inventoryId, quantity);

        return "redirect:/cart";
    }
    //@@@@@@@ API JSON 반환용 @@@@@@@@@@ 장바구니 비동기용
    @PostMapping("/api/{cartItemId}/quantity")
    @ResponseBody
    public Map<String, Object> updateQuantityApi(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long cartItemId,
            @RequestParam int quantity
    ) {
        cartService.updateQuantity(user.getMember().getId(), cartItemId, quantity);

        CartResponse cart = cartService.getCartResponse(user.getMember().getId());

        return Map.of(
                "success", true,
                "itemTotal", cart.getItems().stream()
                        .filter(i -> i.getCartItemId().equals(cartItemId))
                        .findFirst().get().getTotalPrice(),
                "cartTotal", cart.getTotalPrice()
        );
    }
}
