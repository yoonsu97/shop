package com.furniture.shop.product.repository;

import com.furniture.shop.product.dto.request.ProductSearchCondition;
import com.furniture.shop.product.entity.Product;
import com.furniture.shop.security.CustomUserDetails;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;

public interface ProductRepositoryCustom {
//    Page<Product> findAllBySearch(String searchType, String keyword, Pageable pageable);
    Page<Product> search(CustomUserDetails customUserDetails, ProductSearchCondition condition, Pageable pageable);

    // 🔥 메인 전용
    List<Product> findBestProducts(int limit);
    List<Product> findNewProducts(int limit);
}
