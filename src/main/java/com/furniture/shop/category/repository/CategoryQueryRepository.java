package com.furniture.shop.category.repository;

import com.furniture.shop.category.dto.CategoryAdminResponse;
import com.furniture.shop.category.entity.QCategory;
import com.furniture.shop.product.entity.QProduct;
import com.querydsl.core.types.Projections;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class CategoryQueryRepository {

    private final JPAQueryFactory queryFactory;

    public List<CategoryAdminResponse> findAdminCategories() {

        QCategory category = QCategory.category;        // 소분류
        QCategory parent = new QCategory("parent");     // 대분류
        QProduct product = QProduct.product;            // 상품

        return queryFactory
                .select(Projections.fields(
                        CategoryAdminResponse.class,

                        category.id.as("id"),                  // PK
                        parent.name.as("parentName"),           // 대분류명
                        parent.sortOrder.as("parentSortOrder"), // 대분류 sortOrder

                        category.name.as("name"),               // 소분류명
                        category.sortOrder.as("sortOrder"),     // 소분류 sortOrder

                        category.globalOrder.as("globalOrder"), // 전역 번호
                        product.count().as("productCount"),     // 상품 개수

                        category.visible.as("visible"),         // 사용 여부
                        category.updatedAt.as("updatedAt")      // 수정일
                ))

                .from(category)
                .join(category.parent, parent) // 소분류 → 대분류 join
                .leftJoin(product).on(product.category.eq(category)) // 상품 개수 join
                .groupBy(category.id)
                .orderBy(category.globalOrder.asc())
                .fetch();
    }
}
