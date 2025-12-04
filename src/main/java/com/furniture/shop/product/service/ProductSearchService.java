package com.furniture.shop.product.service;

import com.furniture.shop.product.dto.request.ProductSearchCondition;
import com.furniture.shop.product.dto.response.ProductSearchResponse;
import com.furniture.shop.product.entity.Product;
import com.furniture.shop.product.repository.ProductRepository;
import com.furniture.shop.product.repository.ProductRepositoryCustom;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductSearchService {

    private final ProductRepository productRepository;

    public Page<ProductSearchResponse> searchProducts(ProductSearchCondition condition, Pageable pageable) {

        Page<Product> products = productRepository.search(condition, pageable);

        List<ProductSearchResponse> dtoList = products.getContent()
                .stream()
                .map(ProductSearchResponse::new)
                .toList();

        return new PageImpl<>(dtoList, pageable, products.getTotalElements());
    }
}
