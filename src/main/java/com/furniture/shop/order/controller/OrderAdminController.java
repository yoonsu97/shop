package com.furniture.shop.order.controller;

import com.furniture.shop.order.dto.request.OrderSearchCondition;
import com.furniture.shop.order.dto.response.OrderListResponse;
import com.furniture.shop.order.dto.response.OrderResponse;
import com.furniture.shop.order.entity.OrderStatus;
import com.furniture.shop.order.service.OrderService;
import com.furniture.shop.security.CustomUserDetails;
import jakarta.persistence.criteria.From;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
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

//    /* 관리자용 전체 주문 목록 */
//    @GetMapping
//    public String adminOrderList(Model model, Pageable pageable) {
//
//        Page<OrderListResponse> orders = orderService.getAllOrdersForAdmin(pageable); // 서비스 메서드 만들면 됨
//        model.addAttribute("orders", orders);
//        model.addAttribute("page", pageable);
//
//        return "order/admin/order-list"; // templates/admin/order/order-list.html
//    }  //쿼리dsl로 밑에 새로 생성@@@@@@@@@@@@@@@@@@

    @GetMapping
    public String searchOrders(
            @ModelAttribute OrderSearchCondition condition,
            @PageableDefault(size = 10) Pageable pageable,
            Model model) {

        Page<OrderListResponse> orders = orderService.searchOrders(condition, pageable);

        model.addAttribute("orders", orders);
        model.addAttribute("condition", condition);

        return "order/admin/order-list";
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
