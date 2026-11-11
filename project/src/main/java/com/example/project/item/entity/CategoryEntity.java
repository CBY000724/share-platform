package com.example.project.item.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "CATEGORY")
@Getter
@NoArgsConstructor
public class CategoryEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "category_id")
    private Long id;

    @Column(nullable = false)
    private String name; // 카테고리 이름

    // 카테고리 생성자
    public CategoryEntity(String name) {
        this.name = name;
    }
    public void updateName(String name) {
        this.name = name;
    }
}
