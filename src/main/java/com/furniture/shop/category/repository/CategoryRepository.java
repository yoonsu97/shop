package com.furniture.shop.category.repository;

import com.furniture.shop.category.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    Optional<Category> findByParentNameAndName(String parentName, String name);
    // 카테고리 이름으로 조회
    Optional<Category> findByName(String name);

    //1차 카테고리
    List<Category> findAllByParentIsNull();

    //2차 카테고리
    List<Category> findAllByParentId(Long parentId);

    // 필요하다면 중복 체크용
    boolean existsByName(String name);
}
