package com.furniture.shop.product.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProductSearchCondition {
    private String searchType;
    private String keyword;
    private Boolean visible;

//    public String getKeyword() {
//        this.searchType =  searchType;
//        this.keyword = keyword;
//        this.visible = visible;
//        return;
//    }
//
//    public String getSearchType() {
//    }
//    private Long categoryId;

}
