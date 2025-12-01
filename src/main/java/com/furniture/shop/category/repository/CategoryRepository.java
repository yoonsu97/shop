package com.furniture.shop.category.repository;

import com.furniture.shop.category.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    Optional<Category> findByParentNameAndName(String parentName, String childName);
    // 카테고리 이름으로 조회
    Optional<Category> findByName(String name);

    // 필요하다면 중복 체크용
    boolean existsByName(String name);
}
