package com.furniture.shop.cart.service;

import com.furniture.shop.cart.dto.CartItemResponse;
import com.furniture.shop.cart.dto.CartResponse;
import com.furniture.shop.cart.entity.Cart;
import com.furniture.shop.cart.entity.CartItem;
import com.furniture.shop.cart.mapper.CartMapper;
import com.furniture.shop.cart.repository.CartItemRepository;
import com.furniture.shop.cart.repository.CartRepository;
import com.furniture.shop.global.common.exception.CustomException;
import com.furniture.shop.global.common.exception.ErrorCode;
import com.furniture.shop.member.entity.Member;
import com.furniture.shop.member.repository.MemberRepository;
import com.furniture.shop.product.entity.Inventory;
import com.furniture.shop.product.entity.Product;
import com.furniture.shop.product.repository.InventoryRepository;
import com.furniture.shop.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.View;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final MemberRepository memberRepository;
    private final CartMapper cartMapper;
    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;
    private final View error;


    @Transactional
    public Cart getCart(Long memberId) {

        return cartRepository.findByMemberId(memberId)
                .orElseGet(() -> {
                    Member member = memberRepository.findById(memberId)
                            .orElseThrow(() -> new CustomException(ErrorCode.MEMBER_NOT_FOUND));
                    Cart newCart = new Cart(member);
                    return cartRepository.save(newCart);
                });
    }

    public List<CartItem> getSelectedItems(Long memberId, List<Long> itemIds) {

        Cart cart = getCart(memberId);

        return cart.getItems().stream()
                .filter(item -> itemIds.contains(item.getId()))
                .toList();
    }

    @Transactional(readOnly = true)
    public CartResponse getCartResponse(Long memberId) {

        Cart cart = getCart(memberId);
        // CartMapper 가 Cart → CartResponse 전체 변환
        return cartMapper.toCartResponse(cart);
    }

    @Transactional
    public void clearCart(Long memberId) {

        Cart cart = getCart(memberId);
        cart.clearItems();
    }

    @Transactional
    public void removeItem(Long memberId, Long cartItemId) {
        Cart cart = getCart(memberId);

        boolean removed = cart.getItems()
                .removeIf(item -> item.getId().equals(cartItemId));

        if (!removed) {
            throw new CustomException(ErrorCode.CART_EMPTY);
        }
    }

    @Transactional
    public void updateQuantity(Long memberId, Long cartItemId, int quantity) {
        Cart cart = getCart(memberId);

        CartItem cartItem = cart.getItems().stream()
                .filter(item -> item.getId().equals(cartItemId))
                .findFirst()
                .orElseThrow(() -> new CustomException(ErrorCode.CART_EMPTY));

        Inventory inventory = cartItem.getInventory();

        // 🔥 재고 검증 추가
        if (quantity > inventory.getOptQuantity()) {
            throw new CustomException(ErrorCode.EXCEED_STOCK_QUANTITY);
        }

        cartItem.setQuantity(quantity);
    }

    @Transactional
    public void removeSelectedItems(Long memberId, List<Long> itemIds) {
        Cart cart = getCart(memberId);
        cart.getItems().removeIf(item -> itemIds.contains(item.getId()));
    }

    @Transactional
    public void addToCart(Long memberId, Long inventoryId, int quantity) {

        // 0) Member 엔티티 조회
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new CustomException(ErrorCode.MEMBER_NOT_FOUND));

        // 1) 사용자 장바구니 조회 or 생성
        Cart cart = cartRepository.findByMember(member)
                .orElseGet(() -> cartRepository.save(new Cart(member)));

        // 2) 재고 조회
        Inventory inventory = inventoryRepository.findById(inventoryId)
                .orElseThrow(() -> new CustomException(ErrorCode.INVENTORY_NOT_FOUND));

        // 3) 기존 CartItem 유무 확인
        Optional<CartItem> existing = cartItemRepository.findByCartIdAndInventoryId(
                cart.getId(), inventoryId);

        int currentQty = existing.map(CartItem::getQuantity).orElse(0); //기존 장바구니에 있는 수량
        int newTotal = currentQty + quantity;

        if (inventory.getOptQuantity() <= 0) {
            throw new CustomException(ErrorCode.CART_OUT_OF_STOCK);
        }
        // 🔥 4) 재고 검증 (기존 수량 + 새 수량)
        if (newTotal > inventory.getOptQuantity()) {
            newTotal = inventory.getOptQuantity();
        }
        if (existing.isPresent()) {
            CartItem ex = existing.get();
            ex.setQuantity(newTotal);
            return;
        }
        // 4) 신규 CartItem 생성
        CartItem item = new CartItem();
        item.setCart(cart);
        item.setInventory(inventory);
        item.setProduct(inventory.getProduct());
        item.setOptionName(inventory.getOptionName());
        item.setPrice(inventory.getProduct().getPrice());
        item.setQuantity(quantity);

        cartItemRepository.save(item);
    }
}