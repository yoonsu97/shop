package com.furniture.shop.cart.controller;

import com.furniture.shop.cart.dto.CartResponse;
import com.furniture.shop.cart.service.CartService;
import com.furniture.shop.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequiredArgsConstructor
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;

    /**
     * 장바구니 페이지 조회 (GET)
     * - 회원 장바구니 없으면 자동 생성됨
     */
    @GetMapping
    public String cartPage(
            @AuthenticationPrincipal CustomUserDetails user,
            Model model
    ) {
        if (user == null) {
            return "redirect:/login";
        }

        Long memberId = user.getMember().getId();

        // CartResponse DTO 가져오기
        CartResponse cartResponse = cartService.getCartResponse(memberId);

        model.addAttribute("cart", cartResponse);

        // 장바구니 페이지 (너가 만들 파일 경로에 따라 수정)
        return "cart/cart";
    }
}
