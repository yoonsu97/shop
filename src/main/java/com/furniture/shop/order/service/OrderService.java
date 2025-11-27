package com.furniture.shop.order.service;

import com.furniture.shop.order.entity.Orders;
import com.furniture.shop.order.repository.OrderRepository;
import com.furniture.shop.product.entity.Inventory;
import com.furniture.shop.product.entity.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.security.Principal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
//    private final InventoryRepository inventoryRepository;
//
//    public void createOrder(Long inventoryId, int orderQuantity){
//        Inventory inv = inventoryRepository.findById(inventoryId);  //해당옵션찾기
//        inv.decreaseStock(orderQuantity);  //개별옵션수량감소
//
//
//        Product product = inv.getProduct();  //상위id product.java
//        int newTotalStock = inventoryRepository.sumOptQuantityByProductId(product.getId());
//        //                                "select sum(optQuantity)
//        //                                from inventory
//        //                                where product_id = ?"
//        product.changeTotalQuantity(newTotalStock);
//    }

//    public List<Orders> list() {}

}
