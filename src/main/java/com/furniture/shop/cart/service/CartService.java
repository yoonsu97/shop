package com.furniture.shop.cart.service;

import com.furniture.shop.cart.dto.CartItemResponse;
import com.furniture.shop.cart.dto.CartResponse;
import com.furniture.shop.cart.entity.Cart;
import com.furniture.shop.cart.mapper.CartMapper;
import com.furniture.shop.cart.repository.CartRepository;
import com.furniture.shop.member.entity.Member;
import com.furniture.shop.member.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final MemberRepository memberRepository;
    private final CartMapper cartMapper;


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
}