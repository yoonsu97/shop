package com.furniture.shop.product.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ProductSearchCondition {
    private String searchType;
    private String keyword;
    private Boolean visible;
    private Long categoryId;       // 단일 소분류
    private List<Long> categoryIds; // 대분류 → 다중 소분류
    private String sort;

//    public String getKeyword() {
//        this.searchType =  searchType;
//        this.keyword = keyword;
//        this.visible = visible;
//        return;
//    }
//
//    public String getSearchType() {
//    }
//

}
