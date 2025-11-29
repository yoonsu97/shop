package com.furniture.shop.order.controller;

import com.furniture.shop.order.dto.request.OrderCreateRequest;
import com.furniture.shop.order.dto.response.OrderListResponse;
import com.furniture.shop.order.dto.response.OrderResponse;
import com.furniture.shop.order.service.OrderService;
import jakarta.persistence.criteria.From;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    /* ============= 주문 생성 폼 페이지 ============= */
    @GetMapping("/new")
    public String orderForm(Model model) {
        model.addAttribute("orderCreateRequest", new OrderCreateRequest());
        return "order/order-form";   // templates/order/order-form.html
    }

    /* ============= 주문 생성 처리 ============= */
    @PostMapping
    public String createOrder(
            @Valid @ModelAttribute OrderCreateRequest request,
            BindingResult bindingResult
    ) {
        if(bindingResult.hasErrors()) {
            return "order/order-form";
        }

        Long fakeMemberId = 1L; // 로그인 붙기 전 임시
        Long orderId = orderService.createOrder(fakeMemberId, request);

        return "redirect:/orders/" + orderId;
    }

    /* ============= 주문 상세 페이지 ============= */
    @GetMapping("/{orderId}")
    public String orderDetail(@PathVariable Long orderId, Model model) {

        OrderResponse response = orderService.getOrderDetail(orderId);

        model.addAttribute("order", response);

        return "order/order-detail";  // templates/order/order-detail.html
    }

    /* ============= 내 주문 목록 페이지 ============= */
    @GetMapping("/my") //
    public String myOrders(Model model) {

        Long fakeMemberId = 1L; // 로그인 붙기 전 임시
        List<OrderListResponse> list = orderService.getMyOrders(fakeMemberId);

        model.addAttribute("orders", list);

        return "order/order-list";  // templates/order/order-list.html
    }

    /* ============= 주문 취소 ============= */
    @PutMapping("/{orderId}/cancel")
    public String cancelOrder(@PathVariable Long orderId) {

        orderService.cancelOrder(orderId);

        return "redirect:/orders/" + orderId;
    }
}