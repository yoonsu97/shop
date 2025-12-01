package com.furniture.shop.cart.service;

import com.furniture.shop.cart.entity.Cart;
import com.furniture.shop.cart.repository.CartRepository;
import com.furniture.shop.member.entity.Member;
import com.furniture.shop.member.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final MemberRepository memberRepository;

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
}