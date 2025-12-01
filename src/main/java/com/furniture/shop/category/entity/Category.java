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
    private String name;    // 자식 카테고리 이름

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private Category parent;    // 부모 카테고리

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Category> children = new ArrayList<>();

    @OneToMany(mappedBy = "category")
    private List<Product> products = new ArrayList<>();


    //1:N:1
//    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL, orphanRemoval = true)
//    private List<CategoryProduct> categoryProducts = new ArrayList<>();

    @Column(nullable = false)
    private int sortOrder;

    @Column(nullable = false)
    private boolean isVisible = true;

    //생성자
    public Category(String name, Category parent, int sortOrder){
        this.name = name;
        this.parent = parent;
        this.sortOrder = sortOrder;
    }

    public Category(String name) {
        this.name = name;
    }


    //연관편의메서드
    public void addChild(Category child) {
        this.children.add(child);
        child.setParent(this);
    }
    public void removeChild(Category child) {
        this.children.remove(child);
        child.setParent(null);
    }


//    public void addCategoryProduct(CategoryProduct categoryProduct) {
//        this.categoryProducts.add(categoryProduct);
//        categoryProduct.setCategory(this);
//    }
//    public void removeCategoryProduct(CategoryProduct categoryProduct) {
//        this.categoryProducts.remove(categoryProduct);
//        categoryProduct.setCategory(null);
//    }


    public void setParent(Category parent) {
        this.parent = parent;
        if (!parent.getChildren().contains(this)) {
            parent.getChildren().add(this);
        }
    }
}
