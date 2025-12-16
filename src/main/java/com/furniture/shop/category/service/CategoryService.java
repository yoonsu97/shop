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

    // 전체 카테고리 조회 정렬X 일단 불러오기
    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

    // TODO: [REFACTOR]
    // 메서드명이 실제 역할과 불일치
    // findChildrenByParentId 로 변경 고려
    // parentId의 자식 카테고리만 조회 -> api
    public List<CategoryResponse> findById(Long id) {
        List<Category> children = categoryRepository.findAllByParentId(id);
        return children.stream()
                .map(CategoryResponse::from)
                .collect(Collectors.toList());
    }

    // 카테고리(대분류)만 조회. parent가 NULL인 카테고리가 대상
    public List<Category> firstCategory() {
        return categoryRepository.findAllByParentIsNullOrderBySortOrderAsc();
    }


    /*// 관리자 전용 카테고리 조회
    public Page<CategoryAdminResponse> findAdminCategoryList(Pageable pageable) {
        List<CategoryAdminResponse> list = categoryQueryRepository.findAdminCategories();

        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), list.size());

        List<CategoryAdminResponse> pagedContent = (start > end) ? List.of() : list.subList(start, end);

        return new PageImpl<>(pagedContent, pageable, list.size());
    }*/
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

    public List<Category> findChildren(Long parentId) {
        return categoryRepository.findAllByParentId(parentId);
    }

    /*public Page<Category> findAll(Pageable pageable) {
        return categoryRepository.findAll(pageable);
    }*/

    // ⭐ 관리자 리스트용: 대분류 → 소분류 순서로 평탄화(flat)된 정렬 리스트 만들기 */
    /*
    public List<Category> findAllOrdered() {

        // 1. 대분류 정렬 (sortOrder ASC)
        List<Category> parents =
                categoryRepository.findAllByParentIsNullOrderBySortOrderAsc();

        List<Category> result = new ArrayList<>();

        // 2. 대분류 밑에 소분류 붙여서 flat 구조 생성
        for (Category parent : parents) {

            // parent 는 리스트에서 따로 안 쓰고, 자식들만 보여주고 싶다면 주석 유지
            // result.add(parent);

            // 소분류 정렬
            List<Category> children = parent.getChildren()
                    .stream()
                    .sorted(Comparator.comparingInt(Category::getSortOrder))
                    .collect(Collectors.toList());

            // 바로 아래에 붙이기
            result.addAll(children);
        }

        return result;
    }*/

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


    // 소분류ID 리스트
    /*public List<Long> getChildCategoryIds(Long parentId) {
        return categoryRepository.findAllByParentId(parentId)
                .stream()
                .map(Category::getId)
                .toList();
    }*/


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

        Category parent = categoryRepository.findById(req.getParentId())
                .orElseThrow(() -> new CustomException(ErrorCode.PARENT_CATEGORY_NOT_FOUND));

        String newName = req.getName();

        if (!category.getName().equals(newName)) {
            if (categoryRepository.existsByNameAndParentId(newName, parent.getId())) {
                throw new CustomException(ErrorCode.DUPLICATE_SUB_CATEGORY);
            }
        }

        /*int nextSortOrder = categoryRepository.findMaxSortOrderByParent(parent.getId()) + 1;

        category.updateCategory(newName, parent, nextSortOrder, req.isVisible());*/

        category.updateCategory(
                newName,
                parent,
                category.getSortOrder(), // 기존 값 유지
                req.isVisible()
        );

        // reorderGlobalOrder();
    }


    // 개별 삭제
    @Transactional
    public void delete(Long id) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new CustomException(ErrorCode.CATEGORY_NOT_FOUND));

        if (productRepository.existsByCategoryId(id))
            throw new CustomException(ErrorCode.CATEGORY_HAS_PRODUCTS);

        if (category.getParent() != null)
            category.getParent().getChildren().remove(category);

        categoryRepository.delete(category);
        categoryRepository.flush();

        reorderGlobalOrder();
    }

    /** 쇼핑몰에서 진짜 삭제를 할까?
     그냥 미사용 숨김처리로 계속 보관하지 않을까?*/

    // 일괄 삭제
    @Transactional
    public void bulkDelete(List<Long> ids) {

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
    }


    // TODO: [POLICY]
    // 상품이 연결된 카테고리도 미사용 처리 허용 (현재 정책)
    // 정책 변경 시 상품 존재 여부 검증 추가 필요

    // 상품이 있어도 미사용 처리 허용.(관리자 측에서 한 카테고리 전체 숨김하고싶을때 사용)
    @Transactional
    public void bulkDisableWithChildren(List<Long> ids) {

        // ① 선택된 카테고리들 조회
        List<Category> selected = categoryRepository.findAllById(ids);

        // ② 각 카테고리에 대해 재귀적으로 미사용 처리
        for (Category category : selected) {
            disableRecursively(category);
        }
        // reorderGlobalOrder();
    }

    private void disableRecursively(Category category) {

        // 본인 미사용
        category.setVisible(false);

        // 자식들도 전부 미사용
        for (Category child : category.getChildren()) {
            disableRecursively(child);
        }
    }

    @Transactional
    public void bulkEnableWithChildren(List<Long> ids) {

        List<Category> selected = categoryRepository.findAllById(ids);

        for (Category category : selected) {
            enableRecursively(category);
        }
        // reorderGlobalOrder();
    }

    private void enableRecursively(Category category) {

        category.setVisible(true);

        for (Category child : category.getChildren()) {
            enableRecursively(child);
        }
    }

    // TODO: [REFACTOR]
    // System.out → logger(debug)로 교체

    // 전체 소분류의 globalOrder(1,2,3,...)를 다시 매기는 메서드
    @Transactional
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

            //
            c.updateSortOrder(localSort++);

            // 기존 globalOrder 재정렬
            c.setGlobalOrder(global++);
        }

        categoryRepository.flush();
    }



    // 사용자용 대분류
    public List<Category> getVisibleMainCategories() {
        return categoryRepository.findAllByParentIsNullAndVisibleTrueOrderBySortOrderAsc();
    }

    // 사용자용 소분류
    public List<Category> getVisibleChildren(Long parentId) {
        return categoryRepository.findAllByParentIdAndVisibleTrue(parentId);
    }




    /*public void create(CategoryCreateRequest req) {

        Long parentId = req.getParentId();
        String subName = req.getName();
        String mainName = req.getMainCategoryName();

        Category parent = null;

        *//* ============================
       CASE 1: 기존 대분류 선택 시
       → 이 경우는 소분류만 생성됨
       ============================ *//*
        if (parentId != null) {

            parent = categoryRepository.findById(parentId)
                    .orElseThrow(() -> new IllegalArgumentException("부모 카테고리를 찾을 수 없습니다."));

            // 소분류명 필수 체크
            if (subName == null || subName.isBlank()) {
                throw new IllegalArgumentException("소분류명을 입력해야 합니다.");
            }

            // 소분류명 길이 제한
            if (subName.length() > 25) {
                throw new IllegalArgumentException("소분류 이름은 최대 25자까지 가능합니다.");
            }

            // 동일 이름 소분류 중복 체크
            if (categoryRepository.existsByNameAndParentId(subName, parentId)) {
                throw new IllegalStateException("이미 존재하는 소분류명입니다.");
            }

            // sortOrder 자동 증가
            int nextSortOrder = categoryRepository.findMaxSortOrderByParent(parentId) + 1;

            // 소분류 생성
            Category child = new Category(subName, parent, nextSortOrder, req.isVisible());
            categoryRepository.save(child);

            return;
        }


    *//* ============================
       CASE 2: 새 대분류 + 소분류 세트 생성
       (parentId == null)
       ============================ *//*

        // 대분류명 필수
        if (mainName == null || mainName.isBlank()) {
            throw new IllegalArgumentException("새 대분류명을 입력해야 합니다.");
        }

        // 소분류명 필수
        if (subName == null || subName.isBlank()) {
            throw new IllegalArgumentException("소분류명을 입력해야 합니다.");
        }

        // 길이 제한
        if (mainName.length() > 15) {
            throw new IllegalArgumentException("대분류 이름은 최대 15자까지 가능합니다.");
        }
        if (subName.length() > 25) {
            throw new IllegalArgumentException("소분류 이름은 최대 25자까지 가능합니다.");
        }

        // 대분류 중복 검사
        if (categoryRepository.existsByNameAndParentIsNull(mainName)) {
            throw new IllegalStateException("이미 존재하는 대분류명입니다.");
        }

        // 대분류 sortOrder
        int mainSortOrder = categoryRepository.findMaxSortOrderOfMain() + 1;

        // 대분류 생성
        Category mainCategory = new Category(
                mainName,
                null,
                mainSortOrder,
                req.isVisible()
        );

        categoryRepository.save(mainCategory);

        // 소분류 sortOrder
        int childSortOrder = categoryRepository.findMaxSortOrderByParent(mainCategory.getId()) + 1;

        // 소분류 생성
        Category child = new Category(
                subName,
                mainCategory,
                childSortOrder,
                req.isVisible()
        );

        categoryRepository.save(child);
    }*/


    /*public void update(Long id, CategoryUpdateRequest req) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("카테고리를 찾을 수 없습니다."));

        if (req.getParentId() == null) {
            throw new IllegalArgumentException("수정에서는 대분류로 변경할 수 없습니다.");
        }

        Category parent = categoryRepository.findById(req.getParentId())
                .orElseThrow(() -> new IllegalArgumentException("부모 카테고리를 찾을 수 없습니다."));

        String newName = req.getName();

        // 이름 길이 제한
        if (newName != null && newName.length() > 25) {
            throw new IllegalArgumentException("소분류 이름은 최대 25자까지 가능합니다.");
        }

        // 업데이트 중복 체크
        Long currentParentId = (category.getParent() != null) ? category.getParent().getId() : null;
        boolean parentChanged = !req.getParentId().equals(currentParentId);
        boolean nameChanged = !category.getName().equals(newName);

        if ((parentChanged || nameChanged)) {
            if (categoryRepository.existsByNameAndParentId(newName, parent.getId())) {
                throw new IllegalStateException("이미 해당 대분류에 같은 이름의 소분류가 있습니다.");
            }
        }

        // sortOrder 자동 증가
        int nextSortOrder = categoryRepository.findMaxSortOrderByParent(parent.getId()) + 1;

        // 반영
        category.updateCategory(
                newName,
                parent,
                nextSortOrder,
                req.isVisible()
        );
    }*/


    /*// 검색
    public List<Category> search(String keyword) {
        return categoryRepository.findByNameContaining(keyword);
    }*/





//    // 일괄 미사용 처리
//    public void bulkDisable(List<Long> ids) {
//        List<Category> list = categoryRepository.findAllById(ids);
//        list.forEach(c -> c.setVisible(false));
//        // flush 자동
//    }
//
//    // 일괄 사용 처리
//    public void bulkEnable(List<Long> ids) {
//        List<Category> list = categoryRepository.findAllById(ids);
//        list.forEach(c -> c.setVisible(true));
//    }



    /*public Page<Category> findAllOrderedPaged(Pageable pageable) {

        // 1) 대분류를 정렬하여 가져오기
        List<Category> parents = categoryRepository.findAllByParentIsNullOrderBySortOrderAsc();

        List<Category> flatList = new ArrayList<>();

        // 2) 대분류 → 소분류 flat 리스트 생성 (소분류 없으면 제외)
        for (Category parent : parents) {

            List<Category> children = parent.getChildren().stream()
                    .sorted(Comparator.comparingInt(Category::getSortOrder))
                    .collect(Collectors.toList());

            if (children.isEmpty()) {
                continue; // 대분류만 있는 항목은 출력 X
            }

            flatList.addAll(children);
        }

        // 3) 페이징 계산
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), flatList.size());

        List<Category> pagedContent =
                (start > end) ? List.of() : flatList.subList(start, end);

        // 4) PageImpl 생성 후 반환
        return new PageImpl<>(pagedContent, pageable, flatList.size());
    }*/

}
