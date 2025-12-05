package com.furniture.shop.order.repository;

import com.furniture.shop.order.dto.request.OrderSearchCondition;
import com.furniture.shop.order.dto.response.OrderListResponse;
import com.furniture.shop.order.entity.OrderStatus;
import com.furniture.shop.order.entity.QOrderItem;
import com.furniture.shop.order.entity.QOrders;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Expression;
import com.querydsl.core.types.ExpressionUtils;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.Projections;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class OrderRepositoryCustomImpl implements OrderRepositoryCustom{

    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public Page<OrderListResponse> searchOrders(OrderSearchCondition condition, Pageable pageable) {

//        QOrders qOrders = QOrders.orders;

//        이메일 검색
//        주문 상태별 검색
//        최신순 / 상태순 / 주문일자 순

        QOrders orders = QOrders.orders;
        QOrderItem orderItem = QOrderItem.orderItem;

        // =========================
        // 🔥 대표 상품명 서브쿼리
        // =========================
        Expression<String> firstItemNameExp =
                JPAExpressions
                        .select(orderItem.inventory.product.name)
                        .from(orderItem)
                        .where(orderItem.order.id.eq(orders.id))
                        .orderBy(orderItem.id.asc())
                        .limit(1);
        // =========================
        // 🔥 동적 검색 조건
        // =========================
        BooleanBuilder builder = createSearchCondition(condition);

        // =========================
        // 🔥 정렬 조건
        // =========================
        OrderSpecifier<?> orderSpecifier = orders.orderDate.desc();

        if ("status".equals(condition.getSort())) {
            orderSpecifier = orders.status.asc();
        } else if ("price".equals(condition.getSort())) {
            orderSpecifier = orders.finalPrice.desc();
        }

        // =========================
        // 🔥 결과 조회
        // =========================
        List<OrderListResponse> content = jpaQueryFactory
                .select(Projections.fields(
                        OrderListResponse.class,
                        orders.id,
                        orders.orderDate,
                        orders.finalPrice.as("totalPrice"),
                        orders.status,
                        orders.member.email.as("memberEmail"),
                        orders.member.name.as("memberName"),
                        orders.orderItems.size().as("itemCount"),
                        ExpressionUtils.as(firstItemNameExp, "firstItemName")   // 🔥 alias 적용
                ))
                .from(orders)
                .where(builder)
                .orderBy(orderSpecifier)
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        Long total = jpaQueryFactory
                .select(orders.count())
                .from(orders)
                .where(builder)
                .fetchOne();

        return new PageImpl<>(content, pageable, total != null ? total : 0);
    }

        private BooleanBuilder createSearchCondition(OrderSearchCondition condition) {
            QOrders orders = QOrders.orders;
            BooleanBuilder builder = new BooleanBuilder();

            // 🔹 검색어 있을 때만 처리
            if (StringUtils.hasText(condition.getKeyword())) {
                String keyword = condition.getKeyword();
                String type = condition.getSearchType();

                if (type == null || type.isBlank() || "email".equals(type)) {
                    // 이메일 검색
                    builder.and(orders.member.email.containsIgnoreCase(keyword));

                } else if ("name".equals(type)) {
                    // 회원 이름 검색 (원하면)
                    builder.and(orders.member.name.containsIgnoreCase(keyword));

                } else if ("product".equals(type)) {
                    // 🔥 상품명 검색
                    builder.and(
                            orders.orderItems.any()
                                    .inventory.product.name.containsIgnoreCase(keyword)
                    );
                }
            }

            // 🔹 주문 상태 검색
            if (StringUtils.hasText(condition.getOrderStatus())) {
                builder.and(orders.status.eq(OrderStatus.valueOf(condition.getOrderStatus())));
            }
        return builder;
    }
}
