package com.example.project.item.controller;
import com.example.project.item.entity.CategoryEntity;
import com.example.project.item.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryService categoryService;

    // 카테고리 등록
    @PostMapping
    public ResponseEntity<Long> createCategory(@RequestBody Map<String, String> request) {
        String name = request.get("name");
        Long categoryId = categoryService.createCategory(name);
        return ResponseEntity.ok(categoryId);
    }
    // 카테고리 전체 조회
    @GetMapping
    public ResponseEntity<List<CategoryEntity>> getAllCategories() {
        List<CategoryEntity> categories = categoryService.findAllCategories();
        return ResponseEntity.ok(categories);
    }
}

