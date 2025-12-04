package com.furniture.shop.product.service;

import com.furniture.shop.category.entity.Category;
import com.furniture.shop.product.entity.Inventory;
import com.furniture.shop.product.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryService {
    private final InventoryRepository inventoryRepository;

    public List<Inventory> getInventoryNames () {
        return  inventoryRepository.findAll();
    }
    //상품id 조건이 걸림
    public List<Inventory> getInventoryNamesByProductId(Long productId) {
        return inventoryRepository.findByProductId(productId);
    }

    @Transactional
    public Inventory decreaseStock(Long inventoryId, int orderQuantity) {

        Inventory inventory = inventoryRepository.findById(inventoryId)
                .orElseThrow(() -> new RuntimeException("존재하지 않는 옵션 재고입니다."));
        inventory.decreaseStock(orderQuantity);

        return inventory;
    }
    @Transactional
    public Inventory increaseStock(Long inventoryId, int returnQuantity) {

        Inventory inventory = inventoryRepository.findById(inventoryId)
                .orElseThrow(() -> new RuntimeException("존재하지 않는 옵션 재고입니다."));

        inventory.increaseStock(returnQuantity);

        return inventory;
    }
    //수동 업데이트
    @Transactional
    public Inventory updateQuantityManually(Long inventoryId, int newQuantity) {
        Inventory inventory = inventoryRepository.findById(inventoryId)
                .orElseThrow(() -> new RuntimeException("존재하지 않는 옵션 재고입니다."));

        if (newQuantity < 0) {
            throw new IllegalArgumentException("재고 수량은 0 미만이 될 수 없습니다.");
        }

        // 필드 직접 변경
        inventory.setOptQuantity(newQuantity);
        inventory.getProduct().recalculateTotalQuantity();

        return inventory;
    }
}
