package com.furniture.shop.cart.repository;

import com.furniture.shop.cart.entity.Cart;
import com.furniture.shop.member.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CartRepository extends JpaRepository <Cart, Long>{

    Optional<Cart> findByMemberId(Long memberId);

    Optional<Cart> findByMember(Member member);

}
