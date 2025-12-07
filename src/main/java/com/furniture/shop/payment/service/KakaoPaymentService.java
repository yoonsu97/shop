//package com.furniture.shop.payment.service;
//
//import com.furniture.shop.payment.dto.KakaoReadyResponse;
//import lombok.RequiredArgsConstructor;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Service;
//import org.springframework.web.reactive.function.client.WebClient;
//
//import java.util.Map;
//
//@Service
//@RequiredArgsConstructor
//public class KakaoPaymentService {
//
//    @Value("${kakao.admin-key}")
//    private String adminKey;
//
//    private final WebClient webClient = WebClient.builder().build();
//
//    public KakaoReadyResponse ready(String orderId, int amount) {
//
//        return webClient.post()
//                .uri("https://kapi.kakao.com/v1/payment/ready")
//                .header("Authorization", "KakaoAK " + adminKey)
//                .bodyValue(Map.of(
//                        "cid", "TC0ONETIME",
//                        "partner_order_id", orderId,
//                        "partner_user_id", "user-" + orderId,
//                        "item_name", "가구 주문 " + orderId,
//                        "quantity", 1,
//                        "total_amount", amount,
//                        "vat_amount", 0,
//                        "approval_url", "http://localhost:8080/payments/kakao/success?orderId=" + orderId,
//                        "cancel_url", "http://localhost:8080/payments/kakao/cancel",
//                        "fail_url", "http://localhost:8080/payments/kakao/fail"
//                ))
//                .retrieve()
//                .bodyToMono(KakaoReadyResponse.class)
//                .block();
//    }
//
//    public void approve(String tid, String pgToken, String orderId) {
//
//        webClient.post()
//                .uri("https://kapi.kakao.com/v1/payment/approve")
//                .header("Authorization", "KakaoAK " + adminKey)
//                .bodyValue(Map.of(
//                        "cid", "TC0ONETIME",
//                        "tid", tid,
//                        "partner_order_id", orderId,
//                        "partner_user_id", "user-" + orderId,
//                        "pg_token", pgToken
//                ))
//                .retrieve()
//                .bodyToMono(String.class)
//                .block();
//    }
//}
