package com.furniture.shop.product.repository;


import com.furniture.shop.category.entity.QCategory;
import com.furniture.shop.product.dto.request.ProductSearchCondition;
import com.furniture.shop.product.entity.Product;
import com.furniture.shop.product.entity.QProduct;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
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

    @Override
    public Page<Product> search(ProductSearchCondition condition, Pageable pageable) {

        QProduct product = QProduct.product;
        QCategory category = QCategory.category;

        BooleanBuilder builder = createSearchCondition(condition);

        List<Product> content = queryFactory
                .selectFrom(product)
                .leftJoin(product.category, category).fetchJoin()
                .where(builder)
                .orderBy(product.createdAt.desc())
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        Long total = queryFactory
                .select(product.count())
                .from(product)
                .leftJoin(product.category, category)
                .where(builder)
                .fetchOne();

        return new PageImpl<>(content, pageable, total);
    }

    private BooleanBuilder createSearchCondition(ProductSearchCondition condition) {
        BooleanBuilder builder = new BooleanBuilder();

        builder.and(product.deletedAt.isNull());

        //키워드 검색
//         해당값 전달
//        <select name="searchType">
//                <option value="">전체</option>
//                <option value="categoryName" th:selected="${searchType == 'categoryName'}">카테고리명</option>
//                <option value="name" th:selected="${searchType == 'name'}">상품명</option>
//                <!--                        <option value="isVisible" th:selected="${searchType == isVisible}">사용유무</option>-->
//                </select>
        if (StringUtils.hasText(condition.getKeyword())) {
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
        }
        return builder;
    }
}

