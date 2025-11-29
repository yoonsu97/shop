package com.furniture.shop.product.repository;

import com.furniture.shop.product.entity.Product;
import com.furniture.shop.product.entity.ProductImage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductImageRepository extends JpaRepository<ProductImage, Long>{
}
