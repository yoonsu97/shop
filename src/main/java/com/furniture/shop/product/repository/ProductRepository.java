package com.furniture.shop.product.repository;

import com.furniture.shop.product.dto.request.ProductSearchCondition;
import com.furniture.shop.product.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long>, ProductRepositoryCustom {
    //Page<Product> search(ProductSearchCondition condition, Pageable pageable);
    //조회시 DB에서 (hard)삭제된 상품 제외
    //List<Product> findAllByDeletedAtIsNull(Sort sortByCreatedAtDesc);
//    Optional<Product> findById(Long id);
    Optional<Product> findByIdAndDeletedAtIsNullAndIsVisibleIsTrue(Long id);

    @Query("""
    SELECT p FROM Product p
    LEFT JOIN FETCH p.inventories
    WHERE p.id = :id AND p.deletedAt IS NULL
         AND p.isVisible = true
    """)
    Optional<Product> findDetailById(@Param("id") Long id);

    // ProductRepository.java에 추가 상품 더미데이터
    Optional<Product> findByName(String name);

    boolean existsByCategoryId(Long categoryId);
}
