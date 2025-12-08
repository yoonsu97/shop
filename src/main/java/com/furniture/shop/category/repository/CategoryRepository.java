package com.furniture.shop.category.repository;

import com.furniture.shop.category.entity.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    Optional<Category> findByParentNameAndName(String parentName, String name);
    // 카테고리 이름으로 조회
    Optional<Category> findByName(String name);

    // 대분류
    List<Category> findAllByParentIsNull();

    // 카테고리대분류 (정렬 포함)  트리 조회용
    List<Category> findAllByParentIsNullOrderBySortOrderAsc();

    //2차 카테고리
    List<Category> findAllByParentId(Long parentId);

    // 필요하다면 중복 체크용
    boolean existsByName(String name);

    // 검색 기능
    List<Category> findByNameContaining(String keyword);


    Page<Category> findByNameContaining(String keyword, Pageable pageable);
}
