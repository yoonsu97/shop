package com.furniture.shop.order.service;

import com.furniture.shop.order.entity.Orders;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.security.Principal;
import java.util.List;

@Service
public class OrderService {

    @PreAuthorize("hasRole('ADMIN')")
    public List<Orders> list(Principal principal){
        return null;
    }
}
