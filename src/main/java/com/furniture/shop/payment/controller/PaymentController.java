package com.furniture.shop.payment.controller;

import com.furniture.shop.order.entity.Orders;
import com.furniture.shop.order.service.OrderService;
import com.furniture.shop.payment.entity.Payment;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/payments")
public class PaymentController {
}

//    private final OrderService orderService;
//    private final PaymentService paymentService;
//    private final PaymentTossService paymentTossService;
//    private final PaymentKakaoService paymentKakaoService;
//
//    // 1) 토스 결제 준비(Pending 생성)
//    @GetMapping("/toss/pay")
//    public String tossPay(@RequestParam Long orderId) {
//        Orders order = orderService.getOrder(orderId);
//        String checkoutUrl = paymentTossService.requestTossPayment(order);
//        return "redirect:" + checkoutUrl;
//    }
//
//    // 2) 토스 결제 성공 콜백
//    // 결제 성공
//    @GetMapping("/toss/success")
//    public String tossSuccess(
//            @RequestParam Long paymentId,
//            @RequestParam String paymentKey,
//            @RequestParam Long orderId
//    ) {
//        paymentService.approvePayment(paymentId, paymentKey);
//        return "redirect:/orders/" + orderId;
//    }
//
//    // 3) 토스 결제 실패
//    @GetMapping("/toss/fail")
//    public String tossFail(@RequestParam Long paymentId) {
//        paymentService.failPayment(paymentId);
//        return "payment/fail";
//    }
//
//
//
////    // 토스 결제 요청
////    @GetMapping("/toss/pay")
////    public String tossPay(@RequestParam Long orderId) {
////        Orders order = orderService.getOrder(orderId);
////        String checkoutUrl = paymentTossService.requestTossPayment(order);
////
////        return "redirect:" + checkoutUrl;
////    }
////
////
////    // 토스 결제 성공 콜백
////    @GetMapping("/toss/success")
////    public String tossSuccess(
////            @RequestParam Long paymentId,
////            @RequestParam String paymentKey,
////            @RequestParam Long  orderId
////    ) {
////        paymentService.approvePayment(paymentId, paymentKey);
////        return "redirect:/orders/" + orderId;
////    }
////
////    // 토스 결제 실패
////    @GetMapping("/toss/fail")
////    public String tossFail(@RequestParam Long paymentId) {
////
////        paymentService.failPayment(paymentId);
////
////        return "payment/fail";
////    }
//
//    //@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@카카오@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
//    // 카카오 결제 요청
//    @GetMapping("/kakao/pay")
//    public String kakaoPay(@RequestParam Long orderId) {
//
//        Orders order = orderService.getOrder(orderId);
//        String redirectUrl = paymentKakaoService.requestKakaoPayment(order);
//
//        return "redirect:" + redirectUrl;
//    }
//
//    // 카카오 결제 성공 콜백
//    @GetMapping("/kakao/success")
//    public String kakaoSuccess(
//            @RequestParam String pg_token,
//            @RequestParam Long paymentId,
//            @RequestParam Long orderId
//    ) {
//        paymentService.approvePayment(paymentId, pg_token);
//        return "redirect:/orders/" + orderId;
//    }
//
//    // 카카오 결제 실패
//    @GetMapping("/kakao/fail")
//    public String kakaoFail(@RequestParam Long paymentId) {
//
//        paymentService.failPayment(paymentId);
//
//        return "payment/fail";
//    }
//
//    // 카카오 결제 취소
//    @GetMapping("/kakao/cancel")
//    public String kakaoCancel(@RequestParam Long paymentId) {
//
//        paymentService.cancelPayment(paymentId);
//
//        return "payment/cancel";
//    }
//}

