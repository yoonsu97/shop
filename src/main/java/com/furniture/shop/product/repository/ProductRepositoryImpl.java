package com.furniture.shop.product.repository;


import com.furniture.shop.category.entity.QCategory;
import com.furniture.shop.global.security.util.SecurityUtil;
import com.furniture.shop.product.dto.request.ProductSearchCondition;
import com.furniture.shop.product.entity.Product;
import com.furniture.shop.product.entity.QProduct;
import com.furniture.shop.security.CustomUserDetails;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.List;

import static com.furniture.shop.product.entity.QProduct.product;

@Repository
@RequiredArgsConstructor
@Primary
public class ProductRepositoryImpl implements ProductRepositoryCustom {

    private final JPAQueryFactory queryFactory;
    private final SecurityUtil securityUtil;

    QProduct product = QProduct.product;
    QCategory category = QCategory.category;
    QCategory parentCategory = new QCategory("parentCategory");

    @Override
    public Page<Product> search(CustomUserDetails customUserDetails, ProductSearchCondition condition, Pageable pageable) {



        BooleanBuilder builder = createSearchCondition(customUserDetails, condition);

        List<Product> content = queryFactory
                .selectFrom(product)
                .leftJoin(product.category, category).fetchJoin()
                .leftJoin(category.parent, parentCategory)
                .where(builder)
                .orderBy(product.deletedAt.asc().nullsFirst())  //deletedAt이 NULL인 상품(미삭제)을 먼저
                .orderBy(getSortOrder(condition.getSort()))
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        Long total = queryFactory
                .select(product.count())
                .from(product)
                .leftJoin(product.category, category)
                .leftJoin(category.parent, parentCategory)
                .where(builder)
                .fetchOne();

        return new PageImpl<>(content, pageable, total);
    }

    private BooleanBuilder createSearchCondition(CustomUserDetails customUserDetails, ProductSearchCondition condition) {
        BooleanBuilder builder = new BooleanBuilder();

        boolean isAdmin = false;
        if (customUserDetails != null) {
            isAdmin = securityUtil.isAdmin(customUserDetails.getAuthorities());
        }
        if (condition.getCategoryIds() != null && !condition.getCategoryIds().isEmpty()) {
            builder.and(product.category.id.in(condition.getCategoryIds()));
        }

        if (condition.getCategoryId() != null) {
            builder.and(product.category.id.eq(condition.getCategoryId()));
        }

        //키워드 검색
//         해당값 전달
//        <select name="searchType">
//                <option value="">전체</option>
//                <option value="categoryName" th:selected="${searchType == 'categoryName'}">카테고리명</option>
//                <option value="name" th:selected="${searchType == 'name'}">상품명</option>
//                <!--                        <option value="isVisible" th:selected="${searchType == isVisible}">사용유무</option>-->
//                </select>
        /*if (StringUtils.hasText(condition.getKeyword())) {
            if (condition.getSearchType() != null) {
                switch (condition.getSearchType()) {
                    case "categoryName":
                        builder.and(product.category.name.containsIgnoreCase(condition.getKeyword()));
                        break;
                    case "name":
                        builder.and(product.name.containsIgnoreCase(condition.getKeyword()));
                        break;
                    default:
                        // keyword이 없으면 전체 검색 또는 이름으로 검색
                        builder.and(product.name.containsIgnoreCase(condition.getKeyword()));
                }
            }
        }*/
        if (StringUtils.hasText(condition.getKeyword())) {

            String keyword = condition.getKeyword().trim();
            String searchType = condition.getSearchType();

            // searchType 이 null 이거나 비어 있으면 기본: 상품명(name) 검색
            if (!StringUtils.hasText(searchType)) {
                builder.and(
                        product.name.containsIgnoreCase(keyword)
                                .or(category.name.containsIgnoreCase(keyword))
                                .or(parentCategory.name.containsIgnoreCase(keyword))
                );
            }
            else if (searchType.equals("name")) {
                builder.and(product.name.containsIgnoreCase(keyword));
            }
            else if (searchType.equals("categoryName")) {
                builder.and(
                        category.name.containsIgnoreCase(keyword)
                                .or(parentCategory.name.containsIgnoreCase(keyword))
                );
            }
        }

        if(!isAdmin){ //관리자가 아닐떄(=사용자일때)
            builder.and(product.isVisible.isTrue());
            builder.and(product.deletedAt.isNull());
            builder.and(product.category.visible.isTrue());
        }
        return builder;
    }

    private OrderSpecifier<?> getSortOrder(String sort) {

        if (sort == null) return product.createdAt.desc(); // 기본 최신순

        return switch (sort) {
            case "priceAsc" -> product.price.asc();
            case "priceDesc" -> product.price.desc();
            case "popular" -> product.viewCount.desc();  // 조회수 기준 (원하는 값으로 변경)
            default -> product.createdAt.desc();
        };
    }

    @Override
    public List<Product> findBestProducts(int limit) {
        return queryFactory
                .selectFrom(product)
                .leftJoin(product.category).fetchJoin()
                .where(
                        product.deletedAt.isNull(),
                        product.isVisible.isTrue(),
                        product.category.visible.isTrue()
                )
                .orderBy(product.viewCount.desc())
                .limit(limit)
                .fetch();
    }

    @Override
    public List<Product> findNewProducts(int limit) {
        return queryFactory
                .selectFrom(product)
                .leftJoin(product.category).fetchJoin()
                .where(
                        product.deletedAt.isNull(),
                        product.isVisible.isTrue(),
                        product.category.visible.isTrue()
                )
                .orderBy(product.createdAt.desc())
                .limit(limit)
                .fetch();
    }

}

