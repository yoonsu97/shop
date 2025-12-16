package com.furniture.shop.payment.service;

import com.furniture.shop.global.common.exception.CustomException;
import com.furniture.shop.global.common.exception.ErrorCode;
import com.furniture.shop.order.entity.OrderStatus;
import com.furniture.shop.order.entity.Orders;
import com.furniture.shop.order.service.OrderService;
import com.furniture.shop.payment.entity.Payment;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PaymentFacadeService {

    private final OrderService orderService;
    private final PaymentService paymentService;
    private final TossPaymentService tossPaymentService;

    @Transactional
    public void handleTossSuccess(String paymentKey, String tossOrderId) {

        // 🔥 1) ORDER-1 → 1 파싱
        String realOrderId = tossOrderId.split("-")[1];
        Long orderId = Long.valueOf(realOrderId);

        // 🔥 2) DB 주문 조회
        Orders order = orderService.getOrder(orderId);

        // 🔥 3) 주문 상태 검증
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new CustomException(ErrorCode.ALREADY_PAID_ORDER);
        }

        // 🔥 4) DB 금액 조회 (브라우저 금액은 절대 사용 X)
        int realAmount = order.getFinalPrice();

        // 🔥 5) Toss 서버에 confirm 요청 (server → Toss)
        tossPaymentService.approve(paymentKey, tossOrderId, realAmount);

        // 🔥 6) 내부 결제 엔티티 SUCCESS 처리 + 재고 차감 + 장바구니 비우기
        Payment payment = paymentService.getPaymentByOrderId(orderId);
        paymentService.approvePayment(payment.getId(), paymentKey);
    }
}
