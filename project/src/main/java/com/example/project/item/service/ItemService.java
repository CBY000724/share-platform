package com.example.project.item.service;

import com.example.project.item.entity.CategoryEntity;
import com.example.project.item.entity.ItemEntity;
import com.example.project.item.repository.ItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ItemService {

        private final ItemRepository itemRepository;
        private final CategoryService categoryService; // 분리된 카테고리 서비스
//아이템 등록
        @Transactional
        public Long createItem(String title, String description, Integer price, Long categoryId) {
            // 카테고리 조회
            CategoryEntity category = categoryService.findById(categoryId);

            //
            ItemEntity item = new ItemEntity(title, description, price, category);
            ItemEntity savedItem = itemRepository.save(item);

            return savedItem.getId();
        }
// 전체 아이템 목록 조회
        public List<ItemEntity> findAllItems() {
            return itemRepository.findAll();
        }
//특정 카테고리
        public List<ItemEntity> findItemsByCategory(Long categoryId) {
            return itemRepository.findByCategoryId(categoryId);
        }
    }


