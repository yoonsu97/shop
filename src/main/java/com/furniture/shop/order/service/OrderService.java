package com.furniture.shop.order.service;

import com.furniture.shop.cart.entity.Cart;
import com.furniture.shop.cart.entity.CartItem;
import com.furniture.shop.cart.repository.CartRepository;
import com.furniture.shop.cart.service.CartService;
import com.furniture.shop.global.vo.Address;
import com.furniture.shop.member.entity.Member;
import com.furniture.shop.member.repository.MemberRepository;
import com.furniture.shop.order.dto.request.OrderCreateRequest;
import com.furniture.shop.order.dto.request.OrderItemRequest;
import com.furniture.shop.order.dto.response.OrderListResponse;
import com.furniture.shop.order.dto.response.OrderResponse;
import com.furniture.shop.order.entity.Delivery;
import com.furniture.shop.order.entity.OrderItem;
import com.furniture.shop.order.entity.OrderStatus;
import com.furniture.shop.order.entity.Orders;
import com.furniture.shop.order.entity.PaymentMethod;
import com.furniture.shop.order.mapper.OrderMapper;
import com.furniture.shop.order.repository.DeliveryRepository;
import com.furniture.shop.product.repository.InventoryRepository;
import com.furniture.shop.order.repository.OrderRepository;
import com.furniture.shop.product.entity.Inventory;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final InventoryRepository inventoryRepository;
    private final MemberRepository memberRepository;
    private final CartRepository cartRepository;
    private final DeliveryRepository deliveryRepository;
    private final OrderMapper orderMapper;
    private final CartService cartService;

    @Transactional
    public Long createOrderFromCart(Long memberId, OrderCreateRequest request) { //장바구니에서 오더하기
        // 1) 회원 조회
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("회원 정보를 찾을 수 없습니다."));

        Address address = request.getAddress();
        Orders order = new Orders(
                member,
                request.getAddress(),
                request.getReceiverName(),
                request.getReceiverPhone()
        );
        order.setPaymentMethod(request.getPaymentMethod());
//        order.setOrderDate(LocalDateTime.now());

        //  주문 상품 생성
        // 4) 장바구니 조회
        Cart cart = cartService.getCart(memberId);

        List<CartItem> cartItems = cart.getItems();
        if (cartItems.isEmpty()) {
            throw new IllegalArgumentException("장바구니에 상품이 없습니다.");
        }

        // 5) CartItem → OrderItem 변환
        for (CartItem cartItem : cartItems) {
            Inventory inventory = cartItem.getInventory();
            inventory.decreaseStock(cartItem.getQuantity()); // 재고 차감
            int orderPrice = cartItem.getPrice();

            OrderItem orderItem = new OrderItem(
                    inventory,
                    cartItem.getQuantity(),
                    orderPrice
            );
            order.addOrderItem(orderItem);
        }
        order.updatePrice();
        orderRepository.save(order);
        // 8) 배송 엔티티 생성 (status=PREPARING)
        Delivery delivery = new Delivery(order);
        deliveryRepository.save(delivery);

        //orderRepository.save(order);
        cart.clearItems();

        return order.getId();
    }

    @Transactional
    public Long createOrderFromSelectedItems(Long memberId, OrderCreateRequest request, List<Long> itemIds) {

        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("회원 정보를 찾을 수 없습니다."));

        Orders order = new Orders(
                member,
                request.getAddress(),
                request.getReceiverName(),
                request.getReceiverPhone()
        );
        order.setPaymentMethod(request.getPaymentMethod());
        List<CartItem> selectedItems = cartService.getSelectedItems(memberId, itemIds);

        if (selectedItems.isEmpty()) {
            throw new IllegalArgumentException("선택된 상품이 없습니다.");
        }

        for (CartItem item : selectedItems) {
            Inventory inventory = item.getInventory();
            inventory.decreaseStock(item.getQuantity());

            OrderItem orderItem = new OrderItem(
                    inventory,
                    item.getQuantity(),
                    item.getPrice()
            );

            order.addOrderItem(orderItem);
        }

        order.updatePrice();
        orderRepository.save(order);
        Delivery delivery = new Delivery(order);
        deliveryRepository.save(delivery);

        //orderRepository.save(order);

        // 선택된 항목만 카트에서 제거
        cartService.removeSelectedItems(memberId, itemIds);

        return order.getId();
    }

    @Transactional
    public Long createOrderDirect(Long memberId, OrderCreateRequest request) { //장바구니 안보내고 단건 바로 오더하기

        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("회원 정보를 찾을 수 없습니다."));

        Address address = request.getAddress();
        Orders order = new Orders(
                member,
                address,

                request.getReceiverName(),
                request.getReceiverPhone()
        );
//        order.setOrderDate(LocalDateTime.now());
        order.setPaymentMethod(request.getPaymentMethod());

        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException("주문 상품이 없습니다.");
        }

        for (OrderItemRequest itemReq : request.getItems()) {

            Inventory inventory = inventoryRepository.findById(itemReq.getInventoryId())
                    .orElseThrow(() -> new IllegalArgumentException("해당 옵션 상품을 찾을 수 없습니다."));

            // 재고 차감
            inventory.decreaseStock(itemReq.getQuantity());
            int orderPrice = inventory.getProduct().getPrice(); // 현재 상품 가격 기준
            OrderItem orderItem = new OrderItem(
                    inventory,
                    itemReq.getQuantity(),
                    orderPrice
            );

            order.addOrderItem(orderItem);
        }

        order.updatePrice();
        orderRepository.save(order);
        Delivery delivery = new Delivery(order);
        deliveryRepository.save(delivery);
        //orderRepository.save(order);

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
                item.getInventory().increaseStock(item.getCount())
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
    public OrderResponse getOrderDetail(Long orderId) {

        Orders order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("주문을 찾을 수 없습니다."));

        // 1) Orders → OrderResponse 기본 매핑
        OrderResponse response = orderMapper.toOrderResponse(order);

        // 2) OrderItems → OrderItemResponse list 매핑
        response.setOrderItems(orderMapper.toOrderItemResponseList(order.getOrderItems()));

        return response;
    }

    // ----------------------관리자 ---------------------------------------------------------------//

    @Transactional(readOnly = true)
    public List<OrderListResponse> getAllOrdersForAdmin() {
        return orderRepository.findAllByOrderByIdDesc()
                .stream()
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


    @Transactional(readOnly = true)
    public void validateUserOrder(Long orderId, Long memberId) {
        Orders order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("주문을 찾을 수 없습니다."));

        if (!order.getMember().getId().equals(memberId)) {
            throw new AccessDeniedException("이 주문에 접근할 수 없습니다.");
        }
    }
}
