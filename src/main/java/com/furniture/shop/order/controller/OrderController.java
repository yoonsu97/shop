package com.furniture.shop.order.controller;

import com.furniture.shop.cart.entity.Cart;
import com.furniture.shop.cart.entity.CartItem;
import com.furniture.shop.cart.service.CartService;
import com.furniture.shop.global.vo.Address;
import com.furniture.shop.order.dto.request.OrderCreateRequest;
import com.furniture.shop.order.dto.response.OrderListResponse;
import com.furniture.shop.order.dto.response.OrderResponse;
import com.furniture.shop.order.service.OrderService;
import com.furniture.shop.security.CustomUserDetails;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;


import java.util.Collection;
import java.util.List;

@Slf4j
@Controller
@RequiredArgsConstructor
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;
    private final CartService cartService;

    /* ============= 주문 생성 폼 페이지 ============= */
    @GetMapping("/new")
    public String orderForm(
            @RequestParam(value = "itemIds", required = false) List<Long> itemIds,
            @AuthenticationPrincipal CustomUserDetails user,
            Model model
    ) {
        Long memberId = user.getMember().getId();

        List<CartItem> items;

        if (itemIds != null && !itemIds.isEmpty()) {
            items = cartService.getSelectedItems(memberId, itemIds);
        } else {
            items = cartService.getCart(memberId).getItems();
        }

        int total = items.stream()
                .mapToInt(CartItem::getTotalPrice)
                .sum();

        model.addAttribute("cartItems", items);
        model.addAttribute("totalPrice", total);
        model.addAttribute("orderCreateRequest", new OrderCreateRequest());

        return "order/member/order-form";
    }
    /* ====== 바로구매 주문 ====== */
    @PostMapping("/direct")                                           //2차 리펙토링때 서비스 공통화하기
    public String createDirectOrder(
            @Valid @ModelAttribute OrderCreateRequest request,
            BindingResult bindingResult,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        if (bindingResult.hasErrors()) {
            return "order/order-form";
        }
        //Long memberId = Long.valueOf(principal.getName());
        Long memberId = user.getMember().getId();
        Long orderId = orderService.createOrderDirect(memberId, request);

        return "redirect:/orders/" + orderId;
    }

    /* ====== 장바구니 주문 ====== */
    @PostMapping("/cart")
    public String createCartOrder(
            @Valid @ModelAttribute OrderCreateRequest request,
            BindingResult bindingResult,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        Long memberId = user.getMember().getId();

        // 여기서 바로 꺼내 쓸 수 있음
        Address address = request.getAddress();
        Long orderId = orderService.createOrderFromCart(memberId, request);

        return "redirect:/orders/" + orderId;
    }

    /* ============= 주문 상세 페이지 ============= */

    @GetMapping("/{orderId}")
//    @PreAuthorize("isAuthenticated() and ((#writer == principal.username) or hasRole('ADMIN'))")
    public String orderDetail(
            @PathVariable Long orderId,
            @AuthenticationPrincipal CustomUserDetails user,
            Model model
    ) {
        try {
            OrderResponse order = orderService.getOrderDetail(
                    orderId,
                    user.getMember().getId(),
                    user.getAuthorities()
            );

            model.addAttribute("order", order);
            return "order/member/order-detail";

        } catch (AccessDeniedException | IllegalArgumentException e) {
            return "redirect:/orders/my";
        }
    }

    /* ============= 내 주문 목록 페이지 ============= */
    @GetMapping("/my") //
    public String myOrders(Model model,
                           @AuthenticationPrincipal CustomUserDetails user,
                           @PageableDefault(size = 10) Pageable pageable) {

        Long memberId = user.getMember().getId();
        Page<OrderListResponse> orders = orderService.getMyOrders(memberId, pageable);
        model.addAttribute("orders", orders);
        model.addAttribute("page", pageable);

        return "order/member/order-list";  // templates/order/order-list.html
    }

    /* ============= 주문 취소 ============= */
    @PutMapping("/{orderId}/cancel")
    public String cancelOrder(
            @PathVariable Long orderId,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        Long memberId = user.getMember().getId();

        orderService.validateUserOrder(orderId, memberId);

        orderService.cancelOrder(orderId);

        return "redirect:/orders/" + orderId;
    }
}