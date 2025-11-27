package com.furniture.shop.order.controller;

import com.furniture.shop.order.service.OrderService;
import jakarta.persistence.criteria.From;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.security.Principal;


@Controller
@RequestMapping("/admin/orders") //"/admin/**"
@RequiredArgsConstructor
//@PreAuthorize("hasRole('ADMIN')")  // security 2중보안(security의 실수 대비)
public class OrderAdminController {

    private final OrderService orderService;

//    @GetMapping
//    public String list(Principal principal){
//        orderService.list(principal);
//        return "list";
//    }
}
