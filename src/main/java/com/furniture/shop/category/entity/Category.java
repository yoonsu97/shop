package com.furniture.shop.category.entity;

import com.furniture.shop.global.common.entity.BaseTimeEntity;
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
public class Category extends BaseTimeEntity {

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
    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL)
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

    @Column(name = "global_order", nullable = false)
    private int globalOrder;

    // 생성자
    public Category(String name, Category parent, int sortOrder, boolean visible) {
        this.name = name;
        this.sortOrder = sortOrder;
        this.visible = visible;

        if (parent != null) {
            this.changeParent(parent);
        } else {
            this.parent = null;
        }
    }

    public void setGlobalOrder(int globalOrder) {
        this.globalOrder = globalOrder;
    }

    public void updateSortOrder(int sortOrder) {
        this.sortOrder = sortOrder;
    }


    public void changeParent(Category newParent) {

        // 기존 부모가 있으면 children 리스트에서 제거
        if (this.parent != null) {
            this.parent.children.remove(this);
        }

        // 새로운 부모 설정
        this.parent = newParent;

        // 부모의 children 리스트에 추가
        if (newParent != null) {
            newParent.children.add(this);
        }
    }

    // 자식 추가
//    public void addChild(Category child) {
//        this.children.add(child);
//        child.parent = this;
//    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }


    // 카테고리 수정
    public void updateCategory(String name, Category parent, int sortOrder, boolean visible) {
        this.name = name;
        this.sortOrder = sortOrder;
        this.visible = visible;
        this.changeParent(parent);
    }
}
