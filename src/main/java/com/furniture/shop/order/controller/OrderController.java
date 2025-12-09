package com.furniture.shop.order.controller;

import com.furniture.shop.cart.entity.Cart;
import com.furniture.shop.cart.entity.CartItem;
import com.furniture.shop.cart.service.CartService;
import com.furniture.shop.global.vo.Address;
import com.furniture.shop.order.dto.request.OrderCreateRequest;
import com.furniture.shop.order.dto.response.OrderListResponse;
import com.furniture.shop.order.dto.response.OrderResponse;
import com.furniture.shop.order.entity.Orders;
import com.furniture.shop.order.service.OrderService;
import com.furniture.shop.payment.entity.Payment;
import com.furniture.shop.payment.service.PaymentService;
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
    private final PaymentService paymentService;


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

        OrderCreateRequest req = new OrderCreateRequest();
        req.setAddress(new Address());

        model.addAttribute("orderCreateRequest", req);
        model.addAttribute("cartItems", items);
        model.addAttribute("totalPrice", total);
        model.addAttribute("subCategories", null);
        model.addAttribute("selectedCategoryId", null);
//        model.addAttribute("orderCreateRequest", new OrderCreateRequest());

        return "order/member/order-form";
    }
    /* ====== 바로구매 주문 ====== */
    @PostMapping("/direct")
    public String createDirectOrder(
            @Valid @ModelAttribute OrderCreateRequest request,
            BindingResult bindingResult,
            @AuthenticationPrincipal CustomUserDetails user,
            Model model
    ) {
        Long memberId = user.getMember().getId();
        if (bindingResult.hasErrors()) {
            List<CartItem> items = cartService.getCart(memberId).getItems();
            int total = items.stream().mapToInt(CartItem::getTotalPrice).sum();

            model.addAttribute("cartItems", items);
            model.addAttribute("totalPrice", total);
            return "order/member/order-form";
        }

        Long orderId = orderService.createOrderDirect(memberId, request);
        String method = request.getPaymentMethod().name();

        if (method.equals("TOSS")) {
            return "redirect:/payments/toss/pay?orderId=" + orderId;
        }
        else if (method.equals("KAKAO")) {
            return "redirect:/payments/kakao/pay?orderId=" + orderId;
        }
        else if (method.equals("TEST")) {  // 결제창없이 빠르게 넘어가게 개발자테스트용

            // 🔥 TEST 결제: PG 안 거침 → 바로 결제 완료 처리
            Payment payment = paymentService.createPendingPayment(
                    orderService.getOrder(orderId),
                    "TEST"
            );

            paymentService.approvePayment(payment.getId(), "TEST-PAYMENT-KEY");

            return "redirect:/orders/" + orderId;
        }
        else {
            return "redirect:/orders/" + orderId;
        }
    }

//    @PostMapping("/cart")
//    public String createCartOrder(
//            @Valid @ModelAttribute OrderCreateRequest request,
//            BindingResult bindingResult,
//            @AuthenticationPrincipal CustomUserDetails user
//    ) {
//        Long memberId = user.getMember().getId();
//        Long orderId = orderService.createOrderFromCart(memberId, request);
//
//        String method = request.getPaymentMethod().name();
//
//        if (method.equals("TOSS")) {
//            return "redirect:/orders/" + orderId; // 결제창은 주문폼에서 띄움
//        }
//        else if (method.equals("TEST")) {
//            Payment p = paymentService.createPendingPayment(orderService.getOrder(orderId), "TEST");
//            paymentService.approvePayment(p.getId(), "TEST_KEY");
//            return "redirect:/orders/" + orderId;
//        }
//
//        return "redirect:/orders/" + orderId;
//    }

    /* ====== 장바구니 주문 ====== */
    @PostMapping("/cart")
    public String createCartOrder(
            @Valid @ModelAttribute OrderCreateRequest request,
            BindingResult bindingResult,
            @AuthenticationPrincipal CustomUserDetails user,
            Model model
    ) {
        Long memberId = user.getMember().getId();
        if (bindingResult.hasErrors()) {
            List<CartItem> items = cartService.getCart(memberId).getItems();
            int total = items.stream().mapToInt(CartItem::getTotalPrice).sum();

            model.addAttribute("cartItems", items);
            model.addAttribute("totalPrice", total);

            return "order/member/order-form";
        }
        Long orderId = orderService.createOrderFromCart(memberId, request);

        String method = request.getPaymentMethod().name();

        if (method.equals("TOSS")) {
            return "redirect:/payments/toss/pay?orderId=" + orderId;
        }
        else if (method.equals("KAKAO")) {
            return "redirect:/payments/kakao/pay?orderId=" + orderId;
        }
        else if (method.equals("TEST")) {
            // 🔥 TEST 결제 즉시 성공 처리
            Payment payment = paymentService.createPendingPayment(
                    orderService.getOrder(orderId),
                    "TEST"
            );
            paymentService.approvePayment(payment.getId(), "TEST-PAYMENT-KEY");
            return "redirect:/orders/" + orderId;
        }
        else {
            return "redirect:/orders/" + orderId;
        }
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


//@PostMapping("/cart")  //기존
//public String createCartOrder(
//        @Valid @ModelAttribute OrderCreateRequest request,
//        BindingResult bindingResult,
//        @AuthenticationPrincipal CustomUserDetails user
//) {
//    Long memberId = user.getMember().getId();
//    Long orderId = orderService.createOrderFromCart(memberId, request);
//    // 결제수단 분기
//    String method = request.getPaymentMethod().name(); // "TOSS", "KAKAO", etc.
//
//    if (method.equals("TOSS")) {
//        return "redirect:/payments/toss/pay?orderId=" + orderId;
//    }
//    else if (method.equals("KAKAO")) {
//        return "redirect:/payments/kakao/pay?orderId=" + orderId;
//    }
//    else {
//        // 카드 / 무통장 등 PG 사용 안 하는 결제일 경우 → 주문 완료 페이지 이동
//        return "redirect:/orders/" + orderId;
//    }
//}