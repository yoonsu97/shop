package com.furniture.shop.order.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class OrderSearchCondition {
    private String searchType;
    private String sort;
    private String productName;
    private String keyword;
    private String orderStatus;
}
