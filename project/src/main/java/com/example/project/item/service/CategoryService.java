package com.example.project.item.service;
import com.example.project.item.entity.CategoryEntity;
import com.example.project.item.entity.ItemEntity;
import com.example.project.item.repository.CategoryRepository;
import com.example.project.item.repository.ItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryService {
   private final CategoryRepository categoryRepository;
   private final ItemRepository itemRepository;
//    카테고리 등록
    @Transactional
    public Long createCategory(String name) {
        validateName(name);
        CategoryEntity category = new CategoryEntity(name.trim());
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

    @Transactional
    public void updateCategory(Long categoryId, String newName) {
        CategoryEntity category = findById(categoryId);
        validateName(newName);
        category.updateName(newName.trim());
    }

    @Transactional
    public void deleteCategory(Long categoryId) {
        CategoryEntity category = findById(categoryId);
        org.springframework.data.domain.Pageable limitOne = org.springframework.data.domain.PageRequest.of(0, 1);

        List<ItemEntity> items = itemRepository.findByCategoryId(categoryId, limitOne);

        if (!items.isEmpty()) {
            throw new IllegalStateException("해당 카테고리에 등록된 상품이 존재하여 삭제할 수 없습니다.");
        }
        categoryRepository.delete(category);
    }

    private void validateName(String name) {
        if (name == null || name.isBlank() || name.length() > 255) {
            throw new IllegalArgumentException("카테고리명은 1~255자로 입력하세요.");
        }
    }
}
