package com.furniture.shop.category.service;

import com.furniture.shop.category.dto.*;
import com.furniture.shop.category.entity.Category;
import com.furniture.shop.category.repository.CategoryQueryRepository;
import com.furniture.shop.category.repository.CategoryRepository;
import com.furniture.shop.global.common.exception.CustomException;
import com.furniture.shop.global.common.exception.ErrorCode;
import com.furniture.shop.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class CategoryService {

    // TODO: [REFACTOR]
    // 현재 모든 변경마다 전체 globalOrder 재정렬 수행
    // → 데이터 증가 시 성능 이슈 가능
    // → 부모 단위 재정렬 또는 특정 이벤트에서만 호출하도록 개선 필요

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final CategoryQueryRepository categoryQueryRepository;


    /* ======================================================
     * 1. 공통 영역 (기본 조회 / 트리 / 엔티티 접근)
     * ====================================================== */

    // 전체 카테고리 조회 정렬X 일단 불러오기
    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

    // TODO: [REFACTOR]
    // findChildrenByParentId 로 변경 고려 -> 12/17 변경 및 추후 추가 점검 필요
    // parentId의 자식 카테고리만 조회 -> api
    public List<CategoryResponse> findChildrenByParentId(Long id) {
        List<Category> children = categoryRepository.findAllByParentId(id);
        return children.stream()
                .map(CategoryResponse::from)
                .collect(Collectors.toList());
    }

    // 카테고리(대분류)만 조회. parent가 NULL인 카테고리가 대상
    public List<Category> firstCategory() {
        return categoryRepository.findAllByParentIsNullOrderBySortOrderAsc();
    }

    // 전체 트리 구조 (대분류 + 소분류)
    public List<CategoryTreeResponse> getCategoryTree() {
        List<Category> mainCategories =
                categoryRepository.findAllByParentIsNullOrderBySortOrderAsc();

        return mainCategories.stream()
                .map(CategoryTreeResponse::from)
                .collect(Collectors.toList());
    }

    public Category getCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new CustomException(ErrorCode.CATEGORY_NOT_FOUND));
    }

    // admin view전용
    public List<Category> findChildren(Long parentId) {
        return categoryRepository.findAllByParentId(parentId);
    }


    /* ======================================================
     * 2. 관리자 전용 영역 (관리 / 생성 / 수정 / 삭제 / 정렬)
     * ====================================================== */

    /** 관리자 전용 카테고리 검색 (DTO 기반) */
    public Page<CategoryAdminResponse> findAdminCategoryList(Pageable pageable) {

        // 1) 전체 관리자용 DTO 조회
        List<CategoryAdminResponse> list = categoryQueryRepository.findAdminCategories();
        // 3) 페이징
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), list.size());

        List<CategoryAdminResponse> paged =
                (start > end) ? List.of() : list.subList(start, end);

        return new PageImpl<>(paged, pageable, list.size());
    }

    /** 관리자 검색 */
    public Page<CategoryAdminResponse> searchAdminCategories(String keyword, Pageable pageable) {

        List<CategoryAdminResponse> list = categoryQueryRepository.findAdminCategories();

        String lower = keyword.toLowerCase();

        List<CategoryAdminResponse> filtered = list.stream()
                .filter(c ->
                        c.getName().toLowerCase().contains(lower) ||
                                (c.getParentName() != null &&
                                        c.getParentName().toLowerCase().contains(lower))
                )
                .toList();

        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), filtered.size());

        List<CategoryAdminResponse> paged =
                (start > end) ? List.of() : filtered.subList(start, end);

        return new PageImpl<>(paged, pageable, filtered.size());
    }


    public void create(CategoryCreateRequest req) {

        Long parentId = req.getParentId();
        String subName = req.getName();
        String mainName = req.getMainCategoryName();

        // CASE 1: 기존 대분류 아래에 소분류 추가
        if (parentId != null) {
            Category parent = categoryRepository.findById(parentId)
                    .orElseThrow(() -> new CustomException(ErrorCode.PARENT_CATEGORY_NOT_FOUND));

            if (subName == null || subName.isBlank())
                throw new CustomException(ErrorCode.SUB_CATEGORY_NAME_REQUIRED);

            if (categoryRepository.existsByNameAndParentId(subName, parentId))
                throw new CustomException(ErrorCode.DUPLICATE_SUB_CATEGORY);

            // TODO: [REFACTOR]
            // 동시 생성 시 sortOrder 충돌 가능성
            // 운영 단계에서 Lock / Unique 제약 / Optimistic Lock 고려

            int nextSortOrder = categoryRepository.findMaxSortOrderByParent(parentId) + 1;

            Category child = new Category(subName, parent, nextSortOrder, req.isVisible());
            categoryRepository.save(child);

            reorderGlobalOrder(); // 소분류 생성 후 전역 순번 재정렬
            return;
        }

        // CASE 2: 새로운 대분류 + 소분류 생성
        if (mainName == null || mainName.isBlank())
            throw new CustomException(ErrorCode.MAIN_CATEGORY_NAME_REQUIRED);

        if (categoryRepository.existsByNameAndParentIsNull(mainName))
            throw new CustomException(ErrorCode.DUPLICATE_MAIN_CATEGORY);

        int mainSortOrder = categoryRepository.findMaxSortOrderOfMain() + 1;

        Category mainCategory = new Category(mainName, null, mainSortOrder, req.isVisible());
        categoryRepository.save(mainCategory);

        int childSortOrder = categoryRepository.findMaxSortOrderByParent(mainCategory.getId()) + 1;

        Category child = new Category(subName, mainCategory, childSortOrder, req.isVisible());
        categoryRepository.save(child);

        reorderGlobalOrder();
    }

    // TODO: [REFACTOR] update
    // 이름/visible 변경만 있을 경우 재정렬 불필요
    // 부모 변경 시에만 재정렬하도록 분기 가능

    public void update(Long id, CategoryUpdateRequest req) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new CustomException(ErrorCode.CATEGORY_NOT_FOUND));

        Category newParent = categoryRepository.findById(req.getParentId())
                .orElseThrow(() -> new CustomException(ErrorCode.PARENT_CATEGORY_NOT_FOUND));

        boolean parentChanged =
                !Objects.equals(
                        category.getParent().getId(),
                        newParent.getId()
                );

        if (!category.getName().equals(req.getName())) {
            if (categoryRepository.existsByNameAndParentId(req.getName(), newParent.getId())) {
                throw new CustomException(ErrorCode.DUPLICATE_SUB_CATEGORY);
            }
        }

        // 🔥 핵심: 부모가 바뀌면 새 부모 기준 맨 뒤로 보냄
        int newSortOrder = category.getSortOrder();
        if (parentChanged) {
            newSortOrder =
                    categoryRepository.findMaxSortOrderByParent(newParent.getId()) + 1;
        }

        category.updateCategory(
                req.getName(),
                newParent,
                newSortOrder,
                req.isVisible()
        );

        // 전체 자동 재정렬
        reorderGlobalOrder();
    }


    // 삭제 헬퍼 메서드
    private void deleteCategory(Category category) {

        if (productRepository.existsByCategoryId(category.getId())) {
            throw new CustomException(ErrorCode.CATEGORY_HAS_PRODUCTS);
        }

        if (category.getParent() != null) {
            category.getParent().getChildren().remove(category);
        }

        categoryRepository.delete(category);
    }

    public void delete(Long id) {
        deleteCategory(getCategory(id));
        categoryRepository.flush();
        reorderGlobalOrder();
    }

    public void bulkDelete(List<Long> ids) {

        categoryRepository.findAllById(ids)
                .forEach(this::deleteCategory);

        categoryRepository.flush();
        reorderGlobalOrder();
    }

    /*SELECT *
    FROM CATEGORY
    WHERE ID = 7;

    SELECT *
    // DELETE
    FROM CATEGORY
    WHERE ID IN (7, 8, 12, 50);*/

    // deleteAllByIdInBatch db 직빵처리한다. 느낌으로 이해하면 될듯! (코치님께서 알려주신 코드)
    /*public void bulkDelete(List<Long> ids) {

        categoryRepository.deleteAllByIdInBatch(ids);


        reorderGlobalOrder();
    }*/

    // 일괄 삭제
    /*public void bulkDelete(List<Long> ids) {

        for (Long id : ids) {
            if (productRepository.existsByCategoryId(id))
                throw new CustomException(ErrorCode.CATEGORY_HAS_PRODUCTS);

            Category category = categoryRepository.findById(id)
                    .orElseThrow(() -> new CustomException(ErrorCode.CATEGORY_NOT_FOUND));

            if (category.getParent() != null)
                category.getParent().getChildren().remove(category);

            categoryRepository.delete(category);
        }
        categoryRepository.flush();
        reorderGlobalOrder();
    }*/

    /**
     * 카테고리 사용/미사용 재귀 처리
     */
    private void updateVisibleRecursively(Category category, boolean visible) {
        category.setVisible(visible);

        for (Category child : category.getChildren()) {
            updateVisibleRecursively(child, visible);
        }
    }


    // 상품이 있어도 미사용 처리 허용.(관리자 측에서 한 카테고리 전체 숨김하고싶을때 사용)
    public void bulkDisableWithChildren(List<Long> ids) {

        // ① 선택된 카테고리들 조회
        List<Category> selected = categoryRepository.findAllById(ids);

        // ② 각 카테고리에 대해 재귀적으로 미사용 처리
        for (Category category : selected) {
            updateVisibleRecursively(category, false);
        }
        // reorderGlobalOrder();
    }

    /*private void disableRecursively(Category category) {

        // 본인 미사용
        category.setVisible(false);

        // 자식들도 전부 미사용
        for (Category child : category.getChildren()) {
            disableRecursively(child);
        }
    }*/


    public void bulkEnableWithChildren(List<Long> ids) {

        List<Category> selected = categoryRepository.findAllById(ids);

        for (Category category : selected) {
            updateVisibleRecursively(category, true);
        }
        // reorderGlobalOrder();
    }

    /*private void enableRecursively(Category category) {

        category.setVisible(true);

        for (Category child : category.getChildren()) {
            enableRecursively(child);
        }
    }*/

    /**
     * 전체 소분류 재정렬
     * - 부모 기준 sortOrder를 1부터 재계산
     * - 전체 globalOrder를 1부터 재계산
     */
    public void reorderGlobalOrder() {
        System.out.println("🔥 reorderGlobalOrder 실행됨"); // 운영단계에선 시스템 로그 찍기X

        List<Category> children =
                categoryRepository.findAllChildrenOrderByParentSortOrderAndSortOrder();

        int global = 1;
        Long currentParentId = null;
        int localSort = 1;

        for (Category c : children) {

            // 부모가 바뀌면 sortOrder 다시 1부터
            if (!Objects.equals(currentParentId, c.getParent().getId())) {
                currentParentId = c.getParent().getId();
                localSort = 1;
            }

            c.updateSortOrder(localSort++);
            c.setGlobalOrder(global++);
        }

        //categoryRepository.flush();
    }


    /* ======================================================
     * 3. 사용자 전용 영역 (노출 전용 조회)
     * ====================================================== */

    // 사용자용 대분류
    @Transactional(readOnly = true)
    public List<Category> getVisibleMainCategories() {
        return categoryRepository.findAllByParentIsNullAndVisibleTrueOrderBySortOrderAsc();
    }

    // 사용자용 소분류
    @Transactional(readOnly = true)
    public List<Category> getVisibleChildren(Long parentId) {
        return categoryRepository.findAllByParentIdAndVisibleTrue(parentId);
    }
}

