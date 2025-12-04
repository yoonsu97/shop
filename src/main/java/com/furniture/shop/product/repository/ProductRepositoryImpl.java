package com.furniture.shop.product.repository;


import com.furniture.shop.category.entity.QCategory;
import com.furniture.shop.product.entity.Product;
import com.furniture.shop.product.entity.QProduct;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;

@RequiredArgsConstructor
@Primary
public class ProductRepositoryImpl implements ProductRepositoryCustom {

    private final JPAQueryFactory queryFactory;

    @Override
    public Page<Product> search(String keyword, Pageable pageable) {

        QProduct product = QProduct.product;
        QCategory category = QCategory.category;

        if (keyword == null || keyword.isBlank()) {
            keyword = "";
        }

        var condition = product.deletedAt.isNull()
                .and(
                        product.name.containsIgnoreCase(keyword)
                                .or(product.category.name.containsIgnoreCase(keyword))
                );

        List<Product> content = queryFactory
                .selectFrom(product)
                .leftJoin(product.category, category).fetchJoin()
                .where(condition)
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        long total = queryFactory
                .select(product.count())
                .from(product)
                .leftJoin(product.category, category)
                .where(condition)
                .fetchOne();

        return new PageImpl<>(content, pageable, total);
    }
}

