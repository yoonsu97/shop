package com.furniture.shop.order.service;

import com.furniture.shop.cart.entity.Cart;
import com.furniture.shop.cart.entity.CartItem;
import com.furniture.shop.cart.repository.CartRepository;
import com.furniture.shop.cart.service.CartService;
import com.furniture.shop.global.security.util.SecurityUtil;
import com.furniture.shop.global.vo.Address;
import com.furniture.shop.member.entity.Member;
import com.furniture.shop.member.repository.MemberRepository;
import com.furniture.shop.order.dto.request.OrderCreateRequest;
import com.furniture.shop.order.dto.request.OrderItemRequest;
import com.furniture.shop.order.dto.request.OrderSearchCondition;
import com.furniture.shop.order.dto.response.OrderListResponse;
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
    private final CartRepository cartRepository;
    private final DeliveryRepository deliveryRepository;
    private final OrderMapper orderMapper;
    private final CartService cartService;
    private final SecurityUtil securityUtil;

    @Transactional
    public Long createOrderFromCart(Long memberId, OrderCreateRequest request) { //장바구니에서 오더하기
        // 1) 회원 조회
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("회원 정보를 찾을 수 없습니다."));

//        Address address = request.getAddress();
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
//            inventory.decreaseStock(cartItem.getQuantity()); // PG 사 연결하면서 재고차감 시점 변경됨
            if (cartItem.getQuantity() > inventory.getOptQuantity()) { //재고 검증
                throw new IllegalArgumentException("재고 부족으로 주문할 수 없습니다.");
            }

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
//        cart.clearItems();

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

            // 🔥 재고 검증 추가
            if (item.getQuantity() > inventory.getOptQuantity()) {
                throw new IllegalArgumentException("재고 부족으로 주문할 수 없습니다.");
            }

            // 🔥 재고 감소(PG 이후 차감할 거면 제거)
            inventory.decreaseStock(item.getQuantity());

            OrderItem orderItem = new OrderItem(
                    inventory,
                    item.getQuantity(),
                    item.getPrice()
            );

            orderItem.setCartItemId(item.getId());
            order.addOrderItem(orderItem);
        }

        order.updatePrice();
        order.setDeliveryFee(3000);   // 🔥 배송비
        order.calculateFinalPrice();
        orderRepository.save(order);

        Delivery delivery = new Delivery(order);
        deliveryRepository.save(delivery);

        // 🔥 선택된 항목만 장바구니에서 삭제
//        cartService.removeSelectedItems(memberId, itemIds);

        return order.getId();
    }
//    @Transactional
//    public Long createOrderFromSelectedItems(Long memberId, OrderCreateRequest request, List<Long> itemIds) {
//
//        Member member = memberRepository.findById(memberId)
//                .orElseThrow(() -> new IllegalArgumentException("회원 정보를 찾을 수 없습니다."));
//
//        Orders order = new Orders(
//                member,
//                request.getAddress(),
//                request.getReceiverName(),
//                request.getReceiverPhone()
//        );
//        order.setPaymentMethod(request.getPaymentMethod());
//        List<CartItem> selectedItems = cartService.getSelectedItems(memberId, itemIds);
//
//        if (selectedItems.isEmpty()) {
//            throw new IllegalArgumentException("선택된 상품이 없습니다.");
//        }
//
//        for (CartItem item : selectedItems) {
//            Inventory inventory = item.getInventory();
//            inventory.decreaseStock(item.getQuantity());
//
//            OrderItem orderItem = new OrderItem(
//                    inventory,
//                    item.getQuantity(),
//                    item.getPrice()
//            );
//
//            order.addOrderItem(orderItem);
//        }
//
//        order.updatePrice();
//        orderRepository.save(order);
//        Delivery delivery = new Delivery(order);
//        deliveryRepository.save(delivery);
//
//        //orderRepository.save(order);
//
//        // 선택된 항목만 카트에서 제거
//        cartService.removeSelectedItems(memberId, itemIds);
//
//        return order.getId();
//    }

    @Transactional
    public Long createOrderDirect(Long memberId, OrderCreateRequest request) { //장바구니 안보내고 단건 바로 오더하기

        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("회원 정보를 찾을 수 없습니다."));

        Orders order = new Orders(
                member,
                request.getAddress(),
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
            //재고 검증
            if (itemReq.getQuantity() > inventory.getOptQuantity()) {
                throw new IllegalArgumentException("재고가 부족하여 주문할 수 없습니다.");
            }
            // 재고 차감
            //inventory.decreaseStock(itemReq.getQuantity()); // PG 사 연결하면서 재고차감 시점 변경됨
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
    public Page<OrderListResponse> getMyOrders(Long memberId, Pageable pageable) {

        return orderRepository.findByMemberIdOrderByIdDesc(memberId, pageable)
                .map(orderMapper::toOrderListResponse);
    }

    //주문 상세 정보 조회
    @Transactional(readOnly = true)
    public OrderResponse getOrderDetail(
            Long orderId,
            Long currentUserId,
            Collection<? extends GrantedAuthority> authorities
    ) {

        Orders order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("주문을 찾을 수 없습니다."));

        boolean isOwner = order.getMember().getId().equals(currentUserId);
        boolean isAdmin = authorities.stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));

        if (!isOwner && !isAdmin) {
            throw new AccessDeniedException("이 주문에 접근할 수 없습니다.");
        }

        // 1) 기본 매핑
        OrderResponse response = orderMapper.toOrderResponse(order);

        // 2) 주문 아이템 매핑
        response.setOrderItems(
                orderMapper.toOrderItemResponseList(order.getOrderItems())
        );

        return response;
    }

    @Transactional(readOnly = true)   //결제 요청용 메서드라 접근 권한 체크는 하지말자 ??
    public Orders getOrder(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("주문을 찾을 수 없습니다. id=" + orderId));
    }

    @Transactional(readOnly = true)
    public List<Orders> getRecent3Orders(Long memberId) {
        return orderRepository.findTop3ByMemberIdOrderByIdDesc(memberId);
    }

    // ----------------------관리자 ---------------------------------------------------------------//

    @Transactional(readOnly = true)
    public Page<OrderListResponse> getAllOrdersForAdmin(Pageable pageable) {
        return orderRepository.findAllByOrderByIdDesc(pageable)
                .map(orderMapper::toOrderListResponse);
    }

    @Transactional
    public void updateStatus(Long orderId, OrderStatus status) {

        Orders order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("주문을 찾을 수 없습니다."));
        // 상태 변경
        order.changeStatus(status);
        orderRepository.save(order);
    }


    @Transactional(readOnly = true)
    public void validateUserOrder(Long orderId, Long memberId) {
        Orders order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("주문을 찾을 수 없습니다."));

        if (!order.getMember().getId().equals(memberId)) {
            throw new AccessDeniedException("이 주문에 접근할 수 없습니다.");
        }
    }

    public Page<OrderListResponse> searchOrders(OrderSearchCondition condition, Pageable pageable) {
        return orderRepository.searchOrders(condition, pageable);
    }
}

//@Transactional(readOnly = true)         //예시
//public void validateUserOrder(Long orderId, Long memberId, authorities) {
//    Orders order = orderRepository.findById(orderId)
//            .orElseThrow(() -> new IllegalArgumentException("주문을 찾을 수 없습니다."));
//    boolean isAdmin = authorities.stream()
//            .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));
//
//    boolean isOwner = order.getAuthor().getId().equals(memberId);
//    if (!isOwner && !isAdmin) {
//        throw new AccessDeniedException("이 주문에 접근할 수 없습니다.");
//    }
//}
//
//
//
//
//@Transactional
//public void deletePost(Long postId, Long userId, Collection<? extends GrantedAuthority> authorities) {
//
//    Post post = postRepository.findById(postId)
//            .orElseThrow(() -> new PostNotFoundException());
//
//    boolean isAdmin = authorities.stream()
//            .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));
//
//    boolean isOwner = post.getAuthor().getId().equals(userId);
//
//    if (!isOwner && !isAdmin) {
//        throw new AccessDeniedException("작성자 또는 관리자만 삭제할 수 있습니다.");
//    }
//
//    postRepository.delete(post);
//}
//--------
//@Service
//@RequiredArgsConstructor
//@Transactional(readOnly = true) // 기본은 읽기 전용으로 성능 최적화
//public class BoardService {
//
//    private final BoardRepository boardRepository;
//
//    @Transactional // 삭제 작업이므로 쓰기 트랜잭션 필요
//    public void deleteBoard(Long boardId, Member currentMember) {
//
//        // 1. 게시글 조회 (없으면 예외 발생)
//        Board board = boardRepository.findById(boardId)
//                .orElseThrow(() -> new EntityNotFoundException("해당 게시글이 존재하지 않습니다. ID=" + boardId));
//
//        // 2. 권한 검증 로직 (실무 표준)
//        // 로직: "작성자가 아니면서" AND "관리자도 아니라면" -> 예외 던짐
//        if (!isWriter(board, currentMember) && !isAdmin(currentMember)) {
//            throw new AccessDeniedException("삭제 권한이 없습니다."); // 403 Forbidden
//        }
//
//        // 3. 삭제 수행
//        boardRepository.delete(board);
//    }
//
//    // --- 가독성을 위한 검증 헬퍼 메소드 분리 ---
//
//    // 작성자 본인 확인
//    private boolean isWriter(Board board, Member currentMember) {
//        // 객체끼리 비교보다는 안전하게 ID(PK) 값으로 비교하는 것이 좋습니다.
//        return board.getMember().getId().equals(currentMember.getId());
//    }
//
//    // 관리자 여부 확인
//    private boolean isAdmin(Member currentMember) {
//        // Role이 ENUM 타입(ROLE_ADMIN)이라고 가정
//        return currentMember.getRole() == UserRole.ADMIN;
//    }
//}
