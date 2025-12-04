package com.furniture.shop.product.repository;

import com.furniture.shop.product.dto.request.ProductSearchCondition;
import com.furniture.shop.product.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

public interface ProductRepositoryCustom {
//    Page<Product> findAllBySearch(String searchType, String keyword, Pageable pageable);
    Page<Product> search(ProductSearchCondition condition, Pageable pageable);
}
