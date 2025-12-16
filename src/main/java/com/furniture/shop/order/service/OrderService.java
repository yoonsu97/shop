package com.furniture.shop.order.service;

import com.furniture.shop.cart.entity.CartItem;
import com.furniture.shop.cart.repository.CartRepository;
import com.furniture.shop.cart.service.CartService;
import com.furniture.shop.global.common.exception.CustomException;
import com.furniture.shop.global.common.exception.ErrorCode;
import com.furniture.shop.global.security.util.SecurityUtil;
import com.furniture.shop.member.entity.Member;
import com.furniture.shop.member.repository.MemberRepository;
import com.furniture.shop.order.dto.request.OrderCreateRequest;
import com.furniture.shop.order.dto.request.OrderItemRequest;
import com.furniture.shop.order.dto.request.OrderSearchCondition;
import com.furniture.shop.order.dto.response.OrderAdminResponse;
import com.furniture.shop.order.dto.response.OrderResponse;
import com.furniture.shop.order.entity.Delivery;
import com.furniture.shop.order.entity.OrderItem;
import com.furniture.shop.order.entity.OrderStatus;
import com.furniture.shop.order.entity.Orders;
import com.furniture.shop.order.mapper.OrderMapper;
import com.furniture.shop.order.repository.DeliveryRepository;
import com.furniture.shop.product.repository.InventoryRepository;
import com.furniture.shop.order.repository.OrderRepository;
import com.furniture.shop.product.entity.Inventory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.util.Collection;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final InventoryRepository inventoryRepository;
    private final MemberRepository memberRepository;
    private final DeliveryRepository deliveryRepository;
    private final OrderMapper orderMapper;
    private final CartService cartService;

    @Transactional
    public Long createOrderFromSelectedItems(Long memberId, OrderCreateRequest request, List<Long> itemIds) {

        Member member = getMember(memberId);
        Orders order = createOrder(member, request);

        List<CartItem> selectedItems = getValidatedCartItems(memberId, itemIds);
        addOrderItemsFromCart(order, selectedItems);

        finalizeAndSaveOrder(order);
        createDelivery(order);

        return order.getId();
    }

    @Transactional
    public Long createOrderDirect(Long memberId, OrderCreateRequest request) {

        Member member = getMember(memberId);
        Orders order = createOrder(member, request);

        addOrderItemsFromDirectRequest(order, request);

        finalizeAndSaveOrder(order);
        createDelivery(order);

        return order.getId();
    }

    @Transactional
    public void cancelOrder(Long orderId) {
        Orders order = orderRepository.findById(orderId)
                .orElseThrow(() -> new CustomException(ErrorCode.ORDER_ITEM_NOT_FOUND));

        order.cancel();
    }

    //마이페이지 - 주문 목록 조회
    @Transactional(readOnly = true)
    public Page<OrderAdminResponse> getMyOrders(Long memberId, Pageable pageable) {

        return orderRepository.findByMemberIdOrderByIdDesc(memberId, pageable)
                .map(orderMapper::toOrderListResponse);
    }

    //주문 상세 정보 조회
    @Transactional(readOnly = true)
    public OrderResponse getOrderDetail(Long orderId, Long currentUserId, Collection<? extends GrantedAuthority> authorities) {

        Orders order = orderRepository.findById(orderId)
                .orElseThrow(() -> new CustomException(ErrorCode.ORDER_ITEM_NOT_FOUND));

        boolean isOwner = order.getMember().getId().equals(currentUserId);
        boolean isAdmin = authorities.stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));

        if (!isOwner && !isAdmin) {
            throw new AccessDeniedException("이 주문에 접근할 수 없습니다.");
        }
        //주문 기본 매핑해주고 주문아이템 매핑으로 세팅해준다
        OrderResponse response = orderMapper.toOrderResponse(order);
        response.setOrderItems(orderMapper.toOrderItemResponseList(order.getOrderItems()));

        return response;
    }

    @Transactional(readOnly = true)   //결제 요청용 메서드라 접근 권한 체크는 하지말자 ??
    public Orders getOrder(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new CustomException(ErrorCode.ORDER_ACCESS_DENIED));
    }

    @Transactional(readOnly = true)
    public List<Orders> getRecent3Orders(Long memberId) {
        return orderRepository.findTop3ByMemberIdOrderByIdDesc(memberId);
    }
    // -------------------------------------------------------------------------------------------//
    // ----------------------관리자 ---------------------------------------------------------------//
    @Transactional(readOnly = true)
    public Page<OrderAdminResponse> getAllOrdersForAdmin(Pageable pageable) {
        return orderRepository.findAllByOrderByIdDesc(pageable)
                .map(orderMapper::toOrderListResponse);
    }

    @Transactional
    public void updateStatus(Long orderId, OrderStatus status) {

        Orders order = orderRepository.findById(orderId)
                .orElseThrow(() -> new CustomException(ErrorCode.ORDER_ITEM_NOT_FOUND));
        // 상태 변경
        order.changeStatus(status);
        orderRepository.save(order);
    }


    @Transactional(readOnly = true)
    public void validateUserOrder(Long orderId, Long memberId) {
        Orders order = orderRepository.findById(orderId)
                .orElseThrow(() -> new CustomException(ErrorCode.ORDER_ITEM_NOT_FOUND));

        if (!order.getMember().getId().equals(memberId)) {
            throw new CustomException(ErrorCode.ORDER_ACCESS_DENIED);
        }
    }

    public Page<OrderAdminResponse> searchOrders(OrderSearchCondition condition, Pageable pageable) {
        return orderRepository.searchOrders(condition, pageable);
    }

    // --------------------------------------------------------------------------------------------//
    // ----------------------helper 메서드 ---------------------------------------------------------//
    private Member getMember(Long memberId) {
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new CustomException(ErrorCode.MEMBER_NOT_FOUND));
    }

    private Orders createOrder(Member member, OrderCreateRequest request) {
        Orders order = new Orders(
                member,
                request.getAddress(),
                request.getReceiverName(),
                request.getReceiverPhone()
        );
        order.setPaymentMethod(request.getPaymentMethod());
        return order;
    }

    private List<CartItem> getValidatedCartItems(Long memberId, List<Long> itemIds) {
        List<CartItem> items = cartService.getSelectedItems(memberId, itemIds);

        if (items.isEmpty()) {
            throw new CustomException(ErrorCode.NO_SELECTED_ITEMS);
        }
        return items;
    }

    private void addOrderItemsFromCart(Orders order, List<CartItem> items) {

        for (CartItem item : items) {
            Inventory inventory = item.getInventory();

            validateStock(inventory, item.getQuantity());

            OrderItem orderItem = new OrderItem(
                    inventory,
                    item.getQuantity(),
                    item.getPrice()
            );
            orderItem.setCartItemId(item.getId());
            order.addOrderItem(orderItem);
        }
    }

    private void addOrderItemsFromDirectRequest(Orders order, OrderCreateRequest request) {

        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new CustomException(ErrorCode.ORDER_ITEM_NOT_FOUND);
        }

        for (OrderItemRequest itemReq : request.getItems()) {

            Inventory inventory = inventoryRepository.findById(itemReq.getInventoryId())
                    .orElseThrow(() -> new CustomException(ErrorCode.INVENTORY_NOT_FOUND));

            validateStock(inventory, itemReq.getQuantity());

            OrderItem orderItem = new OrderItem(
                    inventory,
                    itemReq.getQuantity(),
                    inventory.getProduct().getPrice()
            );

            order.addOrderItem(orderItem);
        }
    }

    private void validateStock(Inventory inventory, int quantity) {
        if (quantity > inventory.getOptQuantity()) {
            throw new CustomException(ErrorCode.OUT_OF_STOCK);
        }
    }

    private void finalizeAndSaveOrder(Orders order) {
        order.updatePrice();
        order.setDeliveryFee(3000);
        order.calculateFinalPrice();
        orderRepository.save(order);
    }

    private void createDelivery(Orders order) {
        Delivery delivery = new Delivery(order);
        deliveryRepository.save(delivery);
    }
}