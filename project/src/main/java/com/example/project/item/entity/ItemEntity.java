package com.example.project.item.entity;
import com.example.project.member.entity.MemberEntity;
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

    //여러 아이템(Many)은 하나의 카테고리(One)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id") // 외래키(FK) 연결
    private CategoryEntity category;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id") // 외래키(FK) 연결
    private MemberEntity member;

    // 아이템 생성
    public ItemEntity(String title, String description, Integer price, CategoryEntity category, MemberEntity member) {
        this.title = title;
        this.description = description;
        this.price = price;
        this.category = category;
        this.member = member;
    }
//    아이템 업데이트
    public void update(String title, String description, Integer price) {
        this.title = title;
        this.description = description;
        this.price = price;
    }
}
