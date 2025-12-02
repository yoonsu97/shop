package com.furniture.shop.cart.service;

import com.furniture.shop.cart.dto.CartItemResponse;
import com.furniture.shop.cart.dto.CartResponse;
import com.furniture.shop.cart.entity.Cart;
import com.furniture.shop.cart.entity.CartItem;
import com.furniture.shop.cart.mapper.CartMapper;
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

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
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
    public void addToCart(Long memberId, /*Long productId,*/ Long inventoryId, int quantity) {

        Cart cart = getCart(memberId);

        /*Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("상품 없음"));*/

        Inventory inventory = inventoryRepository.findById(inventoryId)
                .orElseThrow(() -> new IllegalArgumentException("옵션 없음"));

        Product product = inventory.getProduct();

        // 이미 같은 옵션이 있는지
        CartItem existing = cart.getItems().stream()
                .filter(i -> i.getInventory().getId().equals(inventoryId))
                .findFirst()
                .orElse(null);

        if (existing != null) {
            existing.updateQuantity(existing.getQuantity() + quantity);
        } else {
            CartItem newItem = CartItem.createCartItem(product, inventory, quantity, product.getPrice());
            cart.addCartItem(newItem);
            cartRepository.save(cart);
        }
    }
}