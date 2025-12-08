package com.furniture.shop.payment.controller;

import com.furniture.shop.order.entity.Orders;
import com.furniture.shop.order.service.OrderService;
import com.furniture.shop.payment.entity.Payment;
import com.furniture.shop.payment.service.PaymentFacadeService;
import com.furniture.shop.payment.service.PaymentService;
import com.furniture.shop.payment.service.TossPaymentService;
import com.furniture.shop.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/payments/toss")
public class TossPaymentController {

    private final TossPaymentService tossPaymentService;
    private final PaymentService paymentService;
    private final OrderService orderService;
    private final PaymentFacadeService paymentFacadeService;

    /**
     * 1) 결제창 띄우는 페이지 렌더링
     * - Toss는 JS로 결제창을 띄우므로 HTML로 이동
     */
    @GetMapping("/pay")
    public String pay(@RequestParam Long orderId, Model model) {

        Orders order = orderService.getOrder(orderId);

        // 결제(PENDING) 생성 또는 기존 결제 재사용
        Payment payment = paymentService.createPendingPayment(order, "TOSS");

        // Toss가 요구하는 orderId 형태로 변환
        String tossOrderId = "ORDER-" + order.getId();   // 최소 6자 이상, 영문 포함

        model.addAttribute("order", order);
        model.addAttribute("payment", payment);
        model.addAttribute("tossOrderId", tossOrderId);

        return "payment/toss-pay";   // templates/payment/toss-pay.html
    }


    /**
     * 2) 결제 성공 처리 (successUrl)
     */
    @GetMapping("/success")
    public String success(
            @RequestParam String paymentKey,
            @RequestParam String orderId   // Toss에서 전달한 "ORDER-1"
//            @RequestParam int amount
    ) {
        paymentFacadeService.handleTossSuccess(paymentKey, orderId);

        // "ORDER-1" → 실제 주문 번호 "1"
        String realOrderId = orderId.split("-")[1];

        // 1) Toss 서버 승인 API 호출
//        tossPaymentService.approve(paymentKey, orderId, amount);
//
//        // 2) 내부 결제 승인 처리
//        Payment payment = paymentService.getPaymentByOrderId(Long.valueOf(realOrderId));
//        paymentService.approvePayment(payment.getId(), paymentKey);

        // 3) 주문 상세 페이지로 이동
        return "redirect:/orders/" + realOrderId;
    }
    /**
     * 3) 결제 실패
     */
    @GetMapping("/fail")
    public String fail(
            @RequestParam(required = false) String message,
            Model model
    ) {
        model.addAttribute("message", message);
        return "payment/fail";
    }

    @PutMapping("/cancel/{orderId}")
    public String cancelPayment(
            @PathVariable Long orderId,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        // 주문 존재/권한 체크
        orderService.validateUserOrder(orderId, user.getMember().getId());

        // 결제 취소 로직 수행
        paymentService.cancelPayment(orderId);

        // 상태 반영 후 주문 상세 페이지로 이동
        return "redirect:/orders/" + orderId;
    }
}