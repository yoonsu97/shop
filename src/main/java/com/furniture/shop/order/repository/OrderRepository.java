package com.furniture.shop.order.repository;

import com.furniture.shop.order.entity.OrderStatus;
import com.furniture.shop.order.entity.Orders;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface OrderRepository extends JpaRepository<Orders, Long>, OrderRepositoryCustom {

    // 마이페이지 - 주문 목록
    Page<Orders> findByMemberIdOrderByIdDesc(Long memberId, Pageable pageable);

    //주문 상태별 조회 - 관리자용 필요시
    Page<Orders> findByStatusOrderByIdDesc(OrderStatus status, Pageable pageable);

    // 관리자용 전체 리스트 조회
    Page<Orders> findAllByOrderByIdDesc(Pageable pageable);

    //메인 대시 보드용
    int countByOrderDateBetween(LocalDateTime start, LocalDateTime end);

    long countByStatus(OrderStatus status);

    List<Orders> findTop5ByOrderByCreatedAtDesc();
}
