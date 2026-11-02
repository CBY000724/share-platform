package com.example.project.item.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "CATEGORY")
@Getter
@NoArgsConstructor // 기본 생성자를 자동으로 만들어줍니다.
public class CategoryEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "category_id")
    private Long id;

    @Column(nullable = false)
    private String name; // 카테고리 이름 (예: 의류, 전자기기 등)

    // 카테고리 생성을 위한 편리한 생성자
    public CategoryEntity(String name) {
        this.name = name;
    }
}
