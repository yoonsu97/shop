package com.furniture.shop.cart.service;

import com.furniture.shop.cart.dto.CartItemResponse;
import com.furniture.shop.cart.dto.CartResponse;
import com.furniture.shop.cart.entity.Cart;
import com.furniture.shop.cart.entity.CartItem;
import com.furniture.shop.cart.mapper.CartMapper;
import com.furniture.shop.cart.repository.CartItemRepository;
import com.furniture.shop.cart.repository.CartRepository;
import com.furniture.shop.member.entity.Member;
import com.furniture.shop.member.repository.MemberRepository;
import com.furniture.shop.product.entity.Inventory;
import com.furniture.shop.product.entity.Product;
import com.furniture.shop.product.repository.InventoryRepository;
import com.furniture.shop.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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


    @Transactional
    public Cart getCart(Long memberId) {

        return cartRepository.findByMemberId(memberId)
                .orElseGet(() -> {
                    Member member = memberRepository.findById(memberId)
                            .orElseThrow(() -> new IllegalArgumentException("회원 정보를 찾을 수 없습니다."));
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
            throw new IllegalArgumentException("장바구니 품목이 존재하지 않습니다.");
        }
    }

    @Transactional
    public void updateQuantity(Long memberId, Long cartItemId, int quantity) {
        Cart cart = getCart(memberId);

        cart.getItems().stream()
                .filter(item -> item.getId().equals(cartItemId))
                .findFirst()
                .ifPresent(item -> item.updateQuantity(quantity));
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
                .orElseThrow(() -> new RuntimeException("회원 없음"));

        // 1) 사용자 장바구니 조회 or 생성
        Cart cart = cartRepository.findByMember(member)
                .orElseGet(() -> cartRepository.save(new Cart(member)));

        // 2) 재고 조회
        Inventory inventory = inventoryRepository.findById(inventoryId)
                .orElseThrow(() -> new RuntimeException("옵션 재고가 존재하지 않습니다."));

        // 3) 기존 CartItem 유무 확인
        Optional<CartItem> existing = cartItemRepository.findByCartIdAndInventoryId(
                cart.getId(), inventoryId);

        if (existing.isPresent()) {
            CartItem ex = existing.get();
            ex.setQuantity(ex.getQuantity() + quantity);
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