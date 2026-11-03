package com.example.project.item.service;
import com.example.project.item.entity.CategoryEntity;
import com.example.project.item.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryService {
   private final CategoryRepository categoryRepository;

//    카테고리 등록
    @Transactional
    public Long createCategory(String name) {
        CategoryEntity category = new CategoryEntity(name);
        CategoryEntity savedCategory = categoryRepository.save(category);
        return savedCategory.getId();
    }
// 카테고리 조회

    public CategoryEntity findById(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 카테고리입니다. id=" + categoryId));
    }
// 카테고리 전체 목록 조회
    public List<CategoryEntity> findAllCategories() {
        return categoryRepository.findAll();
    }
}