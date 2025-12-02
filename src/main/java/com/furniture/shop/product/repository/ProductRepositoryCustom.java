package com.furniture.shop.product.repository;

import com.furniture.shop.product.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductRepositoryCustom {
    Page<Product> search(String keyword, Pageable pageable);
}
