package com.furniture.shop.order.service;

import com.furniture.shop.global.vo.Address;
import com.furniture.shop.member.entity.Member;
import com.furniture.shop.member.repository.MemberRepository;
import com.furniture.shop.order.dto.request.OrderCreateRequest;
import com.furniture.shop.order.dto.request.OrderItemRequest;
import com.furniture.shop.order.dto.response.OrderListResponse;
import com.furniture.shop.order.dto.response.OrderResponse;
import com.furniture.shop.order.entity.OrderItem;
import com.furniture.shop.order.entity.OrderStatus;
import com.furniture.shop.order.entity.Orders;
import com.furniture.shop.order.mapper.OrderMapper;
import com.furniture.shop.order.repository.OrderItemRepository;
import com.furniture.shop.order.repository.OrderRepository;
import com.furniture.shop.product.entity.Inventory;
import com.furniture.shop.product.entity.Product;
import lombok.RequiredArgsConstructor;
import org.aspectj.weaver.ast.Or;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.Principal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final InventoryRepository inventoryRepository;
    private final MemberRepository memberRepository;
    private final OrderMapper orderMapper;

    @Transactional
    public Long createOrder(Long memberId, OrderCreateRequest request) {
        // 1) 회원 조회
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("회원 정보를 찾을 수 없습니다."));

        Address address = request.getAddress();
        Orders order = new Orders(
                member,
                address,
                request.getReceiverName(),
                request.getReceiverPhone()
        );
        //  주문 상품 생성
        for (OrderItemRequest itemReq : request.getItems()) {

            // 1) 선택한 옵션 SKU 조회
            Inventory inventory = inventoryRepository.findById(itemReq.getInventoryId())
                    .orElseThrow(() -> new IllegalArgumentException("해당 옵션 상품을 찾을 수 없습니다."));

            // 2) 재고 차감 @@@@@@@@
            inventory.decreaseStock(itemReq.getQuantity());

            // 3) 구매 당시 가격 (Product 가격)
            int orderPrice = inventory.getProduct().getPrice();

            // 4) OrderItem 생성
            OrderItem orderItem = new OrderItem(
                    inventory,
                    itemReq.getQuantity(),
                    orderPrice
            );
            // 5) 주문에 OrderItem 추가
            order.addOrderItem(orderItem);
        }
        // 총 금액 계산
        order.updatePrice();
        orderRepository.save(order);

        return order.getId();
    }
    /**
     (재고 복구 포함)
     */
    @Transactional
    public void cancelOrder(Long orderId) {
        Orders order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("주문을 찾을 수 없습니다."));

        // 재고 복구
        order.getOrderItems().forEach(item ->
                item.getInventory().increaseStock(item.getQuantity())
        );
        order.changeStatus(OrderStatus.CANCELED);
    }

    //마이페이지 - 주문 목록 조회
    @Transactional(readOnly = true)
    public List<OrderListResponse> getMyOrders(Long memberId) {
        return orderRepository.findByMemberIdOrderByIdDesc(memberId)
                .stream()
                .map(orderMapper::toOrderListResponse)
                .toList();
    }

    //주문 상세 정보 조회
    @Transactional(readOnly = true)
    public OrderResponse getOrderDetail(Long orderId) {
        Orders order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("주문 없음"));
        return orderMapper.toOrderResponse(order);
    }

    // ----------------------관리자 ---------------------------------------------------------------//

    @Transactional(readOnly = true)
    public List<OrderListResponse> getAllOrdersForAdmin() {

        List<Orders> orders = orderRepository.findAllByOrderByIdDesc();

        return orders.stream()
                .map(orderMapper::toOrderListResponse)
                .toList();
    }

    @Transactional
    public void updateStatus(Long orderId, OrderStatus status) {

        Orders order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("주문을 찾을 수 없습니다."));

        // 상태 변경
        order.changeStatus(status);
    }

}
