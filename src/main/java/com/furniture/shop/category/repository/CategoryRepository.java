package com.furniture.shop.category.repository;

import com.furniture.shop.category.entity.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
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

    // 2차 카테고리
    List<Category> findAllByParentId(Long parentId);

    // 대분류 중복체크
    boolean existsByNameAndParentIsNull(String name);

    // 소분류 중복체크
    boolean existsByNameAndParentId(String name, Long parentId);

    // 대분류 sortOrder 자동 증가
    @Query("SELECT COALESCE(MAX(c.sortOrder), 0) FROM Category c WHERE c.parent IS NULL")
    int findMaxSortOrderOfMain();

    // 소분류 sortOrder 자동 증가
    @Query("SELECT COALESCE(MAX(c.sortOrder), 0) FROM Category c WHERE c.parent.id = :parentId")
    int findMaxSortOrderByParent(Long parentId);

    @Query("SELECT c FROM Category c " +
            "WHERE c.parent IS NOT NULL " +
            "ORDER BY c.parent.sortOrder ASC, c.sortOrder ASC, c.id ASC")
    List<Category> findAllChildrenOrderByParentSortOrderAndSortOrder();

    // 검색 기능
    List<Category> findByNameContaining(String keyword);


    Page<Category> findByNameContaining(String keyword, Pageable pageable);

    // 사용자용 대분류
    List<Category> findAllByParentIsNullAndVisibleTrueOrderBySortOrderAsc();

    // 사용자용 소분류
    List<Category> findAllByParentIdAndVisibleTrue(Long parentId);

}
