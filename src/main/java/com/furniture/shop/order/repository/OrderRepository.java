package com.furniture.shop.order.repository;

import com.furniture.shop.order.entity.OrderStatus;
import com.furniture.shop.order.entity.Orders;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface OrderRepository extends JpaRepository<Orders, Long>, OrderRepositoryCustom {

    // 마이페이지 - 주문 목록
    Page<Orders> findByMemberIdOrderByIdDesc(Long memberId, Pageable pageable);

    // 관리자용 전체 리스트 조회
    Page<Orders> findAllByOrderByIdDesc(Pageable pageable);

    //메인 대시 보드용
    int countByOrderDateBetween(LocalDateTime start, LocalDateTime end);

    List<Orders> findTop3ByMemberIdOrderByIdDesc(Long memberId);

    /**
     * 회원 탈퇴 정책 판단용 메서드
     *
     * - 특정 회원에게 진행 중인 주문이 존재하는지 확인한다.
     * - 사용자 탈퇴 / 관리자 탈퇴 공통 정책으로 사용된다.
     * - 진행 중 주문이 하나라도 있으면 탈퇴 불가.
     */
    @Query("""
        select count(o) > 0
        from Orders o
        where o.member.id = :memberId
          and o.status in :statuses
    """)
    boolean existsInProgressOrder(
            @Param("memberId") Long memberId,
            @Param("statuses") List<OrderStatus> statuses
    );


    //관리자 메인페이지 그래프용
    /* 🔥 최근 7일 매출 (finalPrice 합) */
    @Query("""
            SELECT COALESCE(SUM(o.finalPrice), 0)
            FROM Orders o
            WHERE o.orderDate BETWEEN :start AND :end
            """)
    Integer getSalesBetween(LocalDateTime start, LocalDateTime end);

    /* 🔥 주문 상태별 개수 */
    @Query("""
            SELECT o.status, COUNT(o)
            FROM Orders o
            GROUP BY o.status
            """)
    List<Object[]> countGroupByStatus();

    // PAID 주문 누적 등급 시스템
    @Query("""
    SELECT COALESCE(SUM(o.finalPrice), 0)
    FROM Orders o
    WHERE o.member.id = :memberId
      AND o.status = com.furniture.shop.order.entity.OrderStatus.PAID
""")
    long sumPaidTotalPrice(@Param("memberId") Long memberId);


}
