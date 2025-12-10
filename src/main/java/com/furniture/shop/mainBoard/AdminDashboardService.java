package com.furniture.shop.mainBoard;

import com.furniture.shop.member.repository.MemberRepository;
import com.furniture.shop.order.entity.OrderStatus;
import com.furniture.shop.order.repository.OrderRepository;
import com.furniture.shop.visitor.repository.VisitorRepository;
import com.furniture.shop.visitor.entity.Visitor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class AdminDashboardService {

    private final OrderRepository orderRepository;
    private final MemberRepository memberRepository;
    private final VisitorRepository visitorRepository;


    // 오늘 주문 수
    public long getTodayOrderCount() {
        LocalDate today = LocalDate.now();
        return orderRepository.countByOrderDate(today);
    }

    // 총 회원 수
    public long getTotalMemberCount() {
        return memberRepository.count();
    }

    // 배송 대기 수 (배송 준비 중 PREPARING 이거나 READY)
    public long getPendingDeliveryCount() {
        return orderRepository.countByStatus(OrderStatus.PREPARING);
    }

    public int getTodayVisitorCount() {
        return visitorRepository.findByVisitDate(LocalDate.now())
                .map(Visitor::getCount)
                .orElse(0);
    }
}
