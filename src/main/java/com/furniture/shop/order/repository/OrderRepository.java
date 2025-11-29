package com.furniture.shop.order.repository;

import com.furniture.shop.order.entity.OrderStatus;
import com.furniture.shop.order.entity.Orders;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Orders, Long> {

    // 마이페이지 - 주문 목록
    List<Orders> findByMemberIdOrderByIdDesc(Long memberId);

    //주문 상태별 조회 - 관리자용 필요시
    List<Orders> findByStatusOrderByIdDesc(OrderStatus status);

    // 관리자용 전체 리스트 조회
    List<Orders> findAllByOrderByIdDesc();
}
