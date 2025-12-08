//package com.furniture.shop.payment.controller;
//
//import com.furniture.shop.order.entity.Orders;
//import com.furniture.shop.order.service.OrderService;
//import com.furniture.shop.payment.dto.KakaoReadyResponse;
//import com.furniture.shop.payment.entity.Payment;
//import com.furniture.shop.payment.service.KakaoPaymentService;
//import com.furniture.shop.payment.service.PaymentService;
//import lombok.RequiredArgsConstructor;
//import org.springframework.stereotype.Controller;
//import org.springframework.web.bind.annotation.*;
//
//@Controller
//@RequiredArgsConstructor
//@RequestMapping("/payments/kakao")
//public class KakaoPaymentController {
//
//    private final KakaoPaymentService kakaoPaymentService;
//    private final PaymentService paymentService;
//    private final OrderService orderService;
//
//    @GetMapping("/pay")
//    public String pay(@RequestParam Long orderId) {
//
//        Orders order = orderService.getOrder(orderId);
//
//        Payment payment = paymentService.createPendingPayment(order, "KAKAO");
//
//        KakaoReadyResponse res = kakaoPaymentService.ready(
//                String.valueOf(orderId),
//                order.getFinalPrice()
//        );
//
//        payment.setPgPaymentKey(res.getTid());
//
//        return "redirect:" + res.getNext_redirect_pc_url();
//    }
//
//    @GetMapping("/success")
//    public String success(@RequestParam String pg_token, @RequestParam String orderId) {
//
//        Payment payment = paymentService.getPaymentByOrderId(Long.valueOf(orderId));
//
//        kakaoPaymentService.approve(
//                payment.getPgPaymentKey(),
//                pg_token,
//                orderId
//        );
//
//        paymentService.approvePayment(payment.getId(), payment.getPgPaymentKey());
//
//        return "redirect:/orders/" + orderId;
//    }
//
//    @GetMapping("/cancel")
//    public String cancel() {
//        return "payment/cancel";
//    }
//
//    @GetMapping("/fail")
//    public String fail() {
//        return "payment/fail";
//    }
//}