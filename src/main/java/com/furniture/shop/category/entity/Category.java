package com.furniture.shop.category.entity;

import com.furniture.shop.global.common.entity.SoftDeleteEntity;
import com.furniture.shop.product.entity.Product;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@NoArgsConstructor
public class Category extends SoftDeleteEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String name;              // 카테고리명

    // 부모 카테고리 (null 이면 대분류)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private Category parent;

    // 자식 카테고리 목록
    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Category> children = new ArrayList<>();

    // 해당 카테고리에 속한 상품들
    @OneToMany(mappedBy = "category")
    private List<Product> products = new ArrayList<>();

    // 정렬 순서
    @Column(nullable = false)
    private int sortOrder;

    // 노출 여부
    @Column(nullable = false)
    private boolean visible = true;

    // 생성자
    public Category(String name, Category parent, int sortOrder, boolean visible) {
        this.name = name;
        this.parent = parent;
        this.sortOrder = sortOrder;
        this.visible = visible;
    }

    public Category(String name) {
        this.name = name;
    }

    // 부모 설정
    public void setParent(Category parent) {
        this.parent = parent;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    // 카테고리 수정
    public void updateCategory(String name, Category parent, int sortOrder, boolean visible) {
        this.name = name;
        this.parent = parent;
        this.sortOrder = sortOrder;
        this.visible = visible;
    }
}
