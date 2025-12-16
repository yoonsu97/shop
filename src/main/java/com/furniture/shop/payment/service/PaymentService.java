package com.furniture.shop.payment.service;

import com.furniture.shop.cart.entity.Cart;
import com.furniture.shop.cart.repository.CartRepository;
import com.furniture.shop.cart.service.CartService;
import com.furniture.shop.global.common.exception.CustomException;
import com.furniture.shop.global.common.exception.ErrorCode;
import com.furniture.shop.member.entity.Member;
import com.furniture.shop.member.entity.MemberGrade;
import com.furniture.shop.order.entity.OrderItem;
import com.furniture.shop.order.entity.OrderStatus;
import com.furniture.shop.order.entity.Orders;
import com.furniture.shop.order.repository.OrderRepository;
import com.furniture.shop.payment.entity.Payment;
import com.furniture.shop.payment.entity.PaymentMethod;
import com.furniture.shop.payment.entity.PaymentStatus;
import com.furniture.shop.payment.repository.PaymentMethodRepository;
import com.furniture.shop.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentMethodRepository paymentMethodRepository;
    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;
    private final CartService cartService;
    private final TossPaymentService tossPaymentService;


    @Transactional
    public Payment createPendingPayment(Orders order, String methodCode) {

        return paymentRepository.findByOrder(order)
                .orElseGet(() -> {
                    PaymentMethod method = paymentMethodRepository.findByCode(methodCode)
                            .orElseThrow(() -> new CustomException(ErrorCode.PAYMENT_METHOD_REQUIRED));

                    Payment payment = Payment.createPayment(order, method);
                    return paymentRepository.save(payment);
                });
    }

    @Transactional
    public void approvePayment(Long paymentId, String pgKey) {

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new CustomException(ErrorCode.PAYMENT_NOT_FOUND));

        if (payment.getPaymentStatus() == PaymentStatus.SUCCESS) return;

        Orders order = payment.getOrder();

        payment.markAsSuccess(pgKey);
        order.changeStatus(OrderStatus.PAID);

        for (OrderItem item : order.getOrderItems()) {
            item.getInventory().decreaseStock(item.getCount());
        }

        List<Long> cartItemIds = order.getOrderItems().stream()
                .map(OrderItem::getCartItemId)
                .filter(Objects::nonNull)
                .toList();

        if (!cartItemIds.isEmpty()) {
            cartService.removeSelectedItems(
                    order.getMember().getId(),
                    cartItemIds
            );
        }

        //⭐ 등급 자동 갱신
        updateMemberGrade(order);
    }

    @Transactional
    public void failPayment(Long paymentId) {
        paymentRepository.findById(paymentId)
                .orElseThrow()
                .markAsFailed();
    }

    @Transactional
    public void cancelPayment(Long orderId) {

        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new CustomException(ErrorCode.PAYMENT_NOT_FOUND));

        payment.setPaymentStatus(PaymentStatus.CANCELED);
        payment.setCancelledAt(LocalDateTime.now());

        Orders order = payment.getOrder();
        order.cancelByPayment();
    }

    @Transactional(readOnly = true)
    public Payment getPaymentByOrderId(Long orderId) {
        return paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new CustomException(ErrorCode.PAYMENT_NOT_FOUND));
    }

    private void updateMemberGrade(Orders order) {

        Member member = order.getMember();

        long totalPaid =
                orderRepository.sumPaidTotalPrice(member.getId());

        MemberGrade newGrade =
                MemberGrade.calculateByTotal(totalPaid);

        System.out.println("🔥 totalPaid = " + totalPaid);
        System.out.println("🔥 oldGrade = " + member.getGrade());
        System.out.println("🔥 newGrade = " + newGrade);

        member.updateGrade(newGrade);
    }


}

//    @Transactional(readOnly = true)
//    public Payment getPayment(Long paymentId) {
//        return paymentRepository.findById(paymentId)
//                .orElseThrow(() -> new IllegalArgumentException("결제 정보를 찾을 수 없습니다. id=" + paymentId));
//    }
//
//    //주문 발생 시 Payment 엔티티 생성 (PG 요청 전)
//    @Transactional
//    public Payment createPendingPayment(Orders order, String methodCode) {
//
//        // 1️⃣ 이미 결제가 생성된 주문이면 — 그걸 그대로 사용
//        return paymentRepository.findByOrder(order)
//                .orElseGet(() -> {
//                    // 2️⃣ 없으면 새 Payment 생성
//                    PaymentMethod method = paymentMethodRepository.findByCode(methodCode)
//                            .orElseThrow(() -> new IllegalArgumentException("결제수단이 존재하지 않습니다: " + methodCode));
//
//                    Payment payment = Payment.createPayment(order, order.getFinalPrice(), method);
//                    return paymentRepository.save(payment);
//                });
//    }
//
//    @Transactional
//    public void approvePayment(Long paymentId, String paymentKey) {
//
//        // 1) 결제 엔티티 조회
//        Payment payment = paymentRepository.findById(paymentId)
//                .orElseThrow(() -> new IllegalArgumentException("결제 정보를 찾을 수 없습니다."));
//
//        // 주문 조회
//        Orders order = payment.getOrder();
//        // 이미 완료된 주문이라면 중복 처리 방지
//        if (payment.getPaymentStatus() == PaymentStatus.SUCCESS) {
//            return; // 이미 처리된 결제임
//        }
//        // 2) 주문 상태 변경 (PENDING → PAID)
//        order.changeStatus(OrderStatus.PAID);
//
//        // 3) 결제 엔티티 성공 처리 + PG 결제 고유번호 저장
//        payment.markAsSuccess(paymentKey);
//
//
//        // 4) 재고 차감
//        for (OrderItem item : order.getOrderItems()) {
//            Inventory inventory = item.getInventory();
//            inventory.decreaseStock(item.getCount());
//        }
//
//        // 5) 장바구니 비우기
//        Long memberId = order.getMember().getId();
//        Cart cart = cartRepository.findByMemberId(memberId)
//                .orElse(null);
//
//        if (cart != null) {
//            cart.clearItems(); // 장바구니 목록 전체 비우기
//        }
//
//        // 6) 배송 상태도 원하는 경우 변경 가능
//    }
//    //PG 결제 실패 처리
//    @Transactional
//    public void failPayment(Long paymentId) {
//        Payment payment = paymentRepository.findById(paymentId)
//                .orElseThrow(() -> new IllegalArgumentException("결제 정보 없음"));
//
//        payment.markAsFailed();
//    }
//    //취소는 구현 할것인가 ?
//    @Transactional
//    public void cancelPayment(Long paymentId) {
//        Payment payment = paymentRepository.findById(paymentId)
//                .orElseThrow();
//
//        Orders order = payment.getOrder();
//
//        order.changeStatus(OrderStatus.CANCELED);
//        payment.markAsFailed(); // 또는 canceled
//    }
//}
