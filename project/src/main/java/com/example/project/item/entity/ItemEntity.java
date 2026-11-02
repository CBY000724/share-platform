package com.example.project.item.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "ITEM")
@Getter
@NoArgsConstructor
public class ItemEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "item_id")
    private Long id;

    @Column(nullable = false)
    private String title;       // 아이템 제목

    private String description; // 아이템 설명

    private Integer price;      // 가격

    // [중요] 여러 아이템(Many)은 하나의 카테고리(One)에 속합니다.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id") // 데이터베이스 외래키(FK) 연결
    private CategoryEntity category;

    // 아이템 생성을 위한 편리한 생성자
    public ItemEntity(String title, String description, Integer price, CategoryEntity category) {
        this.title = title;
        this.description = description;
        this.price = price;
        this.category = category;
    }
}
