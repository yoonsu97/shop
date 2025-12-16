package com.furniture.shop.order.controller;

import com.furniture.shop.cart.entity.Cart;
import com.furniture.shop.cart.entity.CartItem;
import com.furniture.shop.cart.service.CartService;
import com.furniture.shop.category.service.CategoryService;
import com.furniture.shop.global.vo.Address;
import com.furniture.shop.member.entity.MemberAddress;
import com.furniture.shop.member.service.MemberService;
import com.furniture.shop.order.dto.request.OrderCreateRequest;
import com.furniture.shop.order.dto.response.OrderListResponse;
import com.furniture.shop.order.dto.response.OrderResponse;
import com.furniture.shop.order.entity.Orders;
import com.furniture.shop.order.service.OrderService;
import com.furniture.shop.payment.entity.Payment;
import com.furniture.shop.payment.service.PaymentService;
import com.furniture.shop.product.entity.Inventory;
import com.furniture.shop.product.entity.Product;
import com.furniture.shop.product.repository.InventoryRepository;
import com.furniture.shop.security.CustomUserDetails;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;


import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Slf4j
@Controller
@RequiredArgsConstructor
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;
    private final CartService cartService;
    private final PaymentService paymentService;
    private final InventoryRepository inventoryRepository;
    private final MemberService memberService;
    private final CategoryService categoryService;


    /* ============= 주문 생성 폼 페이지 ============= */
    @GetMapping("/new")
    public String orderForm(
            @RequestParam(value = "itemIds", required = false) List<Long> itemIds,
            @RequestParam(value = "inventoryId", required = false) Long inventoryId,
            @RequestParam(value = "qty", required = false) Integer qty,
            @RequestParam(defaultValue = "false") boolean direct,
            @AuthenticationPrincipal CustomUserDetails user,
            Model model
    ) {
        // 전역 네비용 대분류
        model.addAttribute("globalMainCategories",
                categoryService.getVisibleMainCategories());

        Long memberId = user.getMember().getId();
        List<CartItem> items;

        // ⭐ 1) direct 모드일 경우 inventoryId 보정
        // 기존 JS가 itemIds만 보내기 때문에 필요함
        if (direct) {
            if (inventoryId == null) {
                if (itemIds != null && !itemIds.isEmpty()) {
                    inventoryId = itemIds.get(0); // fallback
                } else {
                    throw new IllegalArgumentException("direct 구매인데 inventoryId가 없습니다.");
                }
            }

            Inventory inv = inventoryRepository.findById(inventoryId)
                    .orElseThrow(() -> new IllegalArgumentException("상품 옵션을 찾을 수 없습니다."));

            Product product = inv.getProduct();
            int quantity = (qty != null ? qty : 1);

            CartItem tempItem = CartItem.createCartItem(product, inv, quantity, product.getPrice());
            items = List.of(tempItem);

            model.addAttribute("directInventoryId", inventoryId);
            model.addAttribute("directQty", quantity);

        }
        // ⭐ 2) direct가 아닐 때 → 장바구니 주문
        else {
            items = cartService.getSelectedItems(memberId, itemIds);
        }

        int total = items.stream()
                .mapToInt(CartItem::getTotalPrice)
                .sum();

        OrderCreateRequest req = new OrderCreateRequest();
        req.setAddress(new Address());

        // ⭐ 기본 배송지 조회
        Optional<MemberAddress> defaultAddressOpt =
                memberService.getDefaultAddress();

        defaultAddressOpt.ifPresent(defaultAddress -> {
            Address addr = new Address();

            addr.setZipcode(defaultAddress.getAddress().getZipcode());
            addr.setAddress1(defaultAddress.getAddress().getAddress1());
            addr.setAddress2(defaultAddress.getAddress().getAddress2());
            addr.setPhone(defaultAddress.getAddress().getPhone());

            // 주문 쪽에서 수령인 따로 쓰고 있으면
            // req.setReceiver(defaultAddress.getRecipient());

            req.setAddress(addr);
        });

        model.addAttribute("orderCreateRequest", req);
        model.addAttribute("cartItems", items);
        model.addAttribute("totalPrice", total);
        model.addAttribute("isDirect", direct);
        model.addAttribute("itemIds", itemIds);

        return "order/member/order-form";
    }
//    @GetMapping("/new")
//    public String orderForm(
//            @RequestParam(value = "itemIds", required = false) List<Long> itemIds,
//            @RequestParam(value = "qty", required = false) Integer qty,  //바로주문하기 js inventoryId 1개만 들어가는 방식으로
//            @RequestParam(defaultValue = "false") boolean direct,
//            @AuthenticationPrincipal CustomUserDetails user,
//            Model model
//    ) {
//        Long memberId = user.getMember().getId();
//        List<CartItem> items;
//
//        if (itemIds != null && !itemIds.isEmpty()) {
//
//            Long inventoryId = itemIds.get(0);
//            Inventory inv = inventoryRepository.findById(inventoryId)
//                    .orElseThrow(() -> new IllegalArgumentException("상품 옵션을 찾을 수 없습니다."));
//
//            Product product = inv.getProduct();
//
//            int quantity = (qty != null ? qty : 1);
//            // “임시 장바구니 아이템” 생성 → 주문폼에 표시 용도
//            CartItem tempItem = CartItem.createCartItem(
//                    product,
//                    inv,
//                    quantity,
//                    product.getPrice()
//            );
//            items = List.of(tempItem);
//
//        } else {
//            items = cartService.getCart(memberId).getItems();
//        }
//
//        int total = items.stream()
//                .mapToInt(CartItem::getTotalPrice)
//                .sum();
//
//        OrderCreateRequest req = new OrderCreateRequest();
//        req.setAddress(new Address());
//
//        model.addAttribute("orderCreateRequest", req);
//        model.addAttribute("cartItems", items);
//        model.addAttribute("totalPrice", total);
//        model.addAttribute("subCategories", null);
//        model.addAttribute("selectedCategoryId", null);
//        if (direct) {
//            model.addAttribute("directInventoryId", itemIds.get(0));
//            model.addAttribute("directQty", qty);
//        }
//        model.addAttribute("isDirect", direct);
////        model.addAttribute("orderCreateRequest", new OrderCreateRequest());
//
//        return "order/member/order-form";
//    }
    /* ====== 바로구매 주문 ====== */
    @PostMapping("/direct")
    public String createDirectOrder(
            @Valid @ModelAttribute OrderCreateRequest request,
            BindingResult bindingResult,
            @AuthenticationPrincipal CustomUserDetails user,
            Model model
    ) {
        Long memberId = user.getMember().getId();


        // 검증 실패 처리
        if (bindingResult.hasErrors()) {
            Long invId = request.getItems().get(0).getInventoryId();
            int qty = request.getItems().get(0).getQuantity();

            Inventory inv = inventoryRepository.findById(invId)
                    .orElseThrow(() -> new IllegalArgumentException("상품 옵션을 찾을 수 없습니다."));
            Product product = inv.getProduct();
            // 바로구매에서는 장바구니 아이템을 불러오지 않음 → temp item 생성
            CartItem temp = CartItem.createCartItem(
                    product,
                    inv,
                    qty,
                    product.getPrice()
            );

            int total = temp.getTotalPrice();

            // GET /orders/new 와 동일한 값 다시 주입
            model.addAttribute("cartItems", List.of(temp));
            model.addAttribute("totalPrice", total);
            model.addAttribute("directInventoryId", invId);
            model.addAttribute("directQty", qty);
            model.addAttribute("isDirect", true);

            return "order/member/order-form";
        }
        // 검증 통과하면 실제 주문 생성
        Long orderId = orderService.createOrderDirect(memberId, request);
        String method = request.getPaymentMethod().name();

        if (method.equals("TOSS")) {
            return "redirect:/payments/toss/pay?orderId=" + orderId;
        }
        else if (method.equals("KAKAO")) {
            return "redirect:/payments/kakao/pay?orderId=" + orderId;
        }
        else if (method.equals("TEST")) {
            Payment payment = paymentService.createPendingPayment(
                    orderService.getOrder(orderId),
                    "TEST"
            );
            paymentService.approvePayment(payment.getId(), "TEST-PAYMENT-KEY");
            return "redirect:/orders/" + orderId;
        }
        return "redirect:/orders/" + orderId;
    }

    /* ====== 장바구니 주문 ====== */
    @PostMapping("/cart")
    public String createCartOrder(
            @RequestParam(value = "itemIds", required = false) List<Long> itemIds,
            @Valid @ModelAttribute OrderCreateRequest request,
            BindingResult bindingResult,
            @AuthenticationPrincipal CustomUserDetails user,
            Model model
    ) {
        if (itemIds == null || itemIds.isEmpty()) {
            return "redirect:/cart"; // 방어
        }

        Long memberId = user.getMember().getId();

        if (bindingResult.hasErrors()) {
            List<CartItem> items = cartService.getSelectedItems(memberId, itemIds);
            int total = items.stream().mapToInt(CartItem::getTotalPrice).sum();

            model.addAttribute("cartItems", items);
            model.addAttribute("totalPrice", total);
            model.addAttribute("isDirect", false);
            model.addAttribute("itemIds", itemIds);

            return "order/member/order-form";
        }

        Long orderId =
                orderService.createOrderFromSelectedItems(memberId, request, itemIds);

        return "redirect:/payments/toss/pay?orderId=" + orderId;
    }

    /* ============= 주문 상세 페이지 ============= */
    @GetMapping("/{orderId}")
//    @PreAuthorize("isAuthenticated() and ((#writer == principal.username) or hasRole('ADMIN'))")
    public String orderDetail(
            @PathVariable Long orderId,
            @AuthenticationPrincipal CustomUserDetails user,
            Model model
    ) {
        try {
            OrderResponse order = orderService.getOrderDetail(
                    orderId,
                    user.getMember().getId(),
                    user.getAuthorities()
            );

            model.addAttribute("order", order);
            return "order/member/order-detail";

        } catch (AccessDeniedException | IllegalArgumentException e) {
            return "redirect:/orders/my";
        }
    }

    /* ============= 내 주문 목록 페이지 ============= */
    @GetMapping("/my") //
    public String myOrders(Model model,
                           @AuthenticationPrincipal CustomUserDetails user,
                           @PageableDefault(size = 10) Pageable pageable) {

        Long memberId = user.getMember().getId();
        Page<OrderListResponse> orders = orderService.getMyOrders(memberId, pageable);
        model.addAttribute("orders", orders);
        model.addAttribute("page", pageable);

        return "order/member/order-list";  // templates/order/order-list.html
    }

    /* ============= 주문 취소 ============= */
    @PutMapping("/{orderId}/cancel")
    public String cancelOrder(
            @PathVariable Long orderId,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        Long memberId = user.getMember().getId();

        orderService.validateUserOrder(orderId, memberId);

        orderService.cancelOrder(orderId);

        return "redirect:/orders/" + orderId;
    }
}