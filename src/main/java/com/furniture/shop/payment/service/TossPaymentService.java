package com.furniture.shop.payment.service;

import com.furniture.shop.order.entity.Orders;
import com.furniture.shop.payment.entity.Payment;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Base64;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class TossPaymentService {

    @Value("${toss.secret-key}")
    private String secretKey;

    private final WebClient webClient = WebClient.builder().build();

    public void approve(String paymentKey, String orderId, int amount) {

        String auth = "Basic " + Base64.getEncoder()
                .encodeToString((secretKey + ":").getBytes());

        webClient.post()
                .uri("https://api.tosspayments.com/v1/payments/confirm")
                .header("Authorization", auth)
                .bodyValue(Map.of(
                        "paymentKey", paymentKey,
                        "orderId", orderId,
                        "amount", amount
                ))
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }

}

//@Service
//@RequiredArgsConstructor
//public class PaymentTossService {
//
//    private final PaymentService paymentService;
//    private final RestTemplate restTemplate = new RestTemplate();
//
//    @Value("${toss.secret-key}")
//    private String SECRET_KEY;
//
//    public String requestTossPayment(Orders order) {
//
//        Payment payment = paymentService.createPendingPayment(order, "TOSS");
//
//        Map<String, Object> body = Map.of(
//                "amount", order.getFinalPrice(),
//                "orderId", order.getId().toString(),
//                "orderName", "주문 결제",
//                "successUrl", "http://localhost:8080/payments/toss/success?paymentId=" + payment.getId(),
//                "failUrl", "http://localhost:8080/payments/toss/fail?paymentId=" + payment.getId(),
//                "customerName", order.getReceiverName(),
//                "customerEmail", "user@test.com",  // 임시값
//                "customerMobilePhone", order.getReceiverPhone()
//        );
//        System.out.println("Toss 요청 orderId = " + order.getId());
//        System.out.println("Toss 요청 paymentId = " + payment.getId());
//
//        HttpHeaders headers = new HttpHeaders();
//        headers.setContentType(MediaType.APPLICATION_JSON);
//
//        // Toss: Authorization: Basic base64(secret-key + ":")
//        headers.setBasicAuth(SECRET_KEY, "");
//
//        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
//
//        ResponseEntity<Map> response = restTemplate.postForEntity(
//                "https://api.tosspayments.com/v1/payments",
//                entity,
//                Map.class
//        );
//
//        return (String) response.getBody().get("checkoutUrl");
//    }
//
//    public void confirmPayment(Long paymentId, String paymentKey) {
//        paymentService.approvePayment(paymentId, paymentKey);
//    }
//}
