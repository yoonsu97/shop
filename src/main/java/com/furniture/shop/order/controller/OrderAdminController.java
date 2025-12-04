package com.furniture.shop.order.controller;

import com.furniture.shop.order.dto.response.OrderListResponse;
import com.furniture.shop.order.dto.response.OrderResponse;
import com.furniture.shop.order.entity.OrderStatus;
import com.furniture.shop.order.service.OrderService;
import com.furniture.shop.security.CustomUserDetails;
import jakarta.persistence.criteria.From;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;


@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/orders")
public class OrderAdminController {

    private final OrderService orderService;

    /* 관리자용 전체 주문 목록 */
    @GetMapping
    public String adminOrderList(Model model) {

        List<OrderListResponse> orders = orderService.getAllOrdersForAdmin(); // 서비스 메서드 만들면 됨
        model.addAttribute("orders", orders);

        return "order/admin/order-list"; // templates/admin/order/order-list.html
    }

    /* 관리자 주문 상세 */
    @GetMapping("/{orderId}")
    public String adminOrderDetail(@PathVariable Long orderId,
                                   @AuthenticationPrincipal CustomUserDetails user,
                                   Model model) {

        OrderResponse response = orderService.getOrderDetail(orderId, user.getMember().getId(), user.getAuthorities());
        model.addAttribute("order", response);

        return "order/admin/order-detail";
    }

    /* 배송/주문 상태 변경 */
    @PutMapping("/{orderId}/status")
    @ResponseBody
    public String updateOrderStatus(
            @PathVariable Long orderId,
            @RequestParam("status") OrderStatus status) {

        orderService.updateStatus(orderId, status);
        return "OK";
    }
}
