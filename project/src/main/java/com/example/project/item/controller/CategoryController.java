package com.example.project.item.controller;
import com.example.project.item.entity.CategoryEntity;
import com.example.project.item.entity.ItemEntity;
import com.example.project.item.service.CategoryService;
import com.example.project.item.service.ItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;
    private final ItemService itemService;

    @GetMapping("/category-page")
    public String showCategoryPage() {
        return "item/Category";
    }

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
    @GetMapping("/{categoryId}/items")
    public ResponseEntity<List<ItemEntity>> getItemsByCategory(
            @PathVariable("categoryId") Long categoryId,
            @RequestParam(value = "page", defaultValue = "0") int page) {

        Pageable pageable = PageRequest.of(page, 6, Sort.by("id").descending());
        List<ItemEntity> items = itemService.findItemsByCategoryWithPaging(categoryId, pageable);

        return ResponseEntity.ok(items);
    }

    @PostMapping("/items")
    public ResponseEntity<Void> createItem(
            @RequestParam("title") String title,
            @RequestParam("price") int price,
            @RequestParam("categoryId") Long categoryId,
            @RequestParam(value = "file", required = false) org.springframework.web.multipart.MultipartFile file) {

        try {
            String description = "https://placehold.co";
            if (file != null && !file.isEmpty()) {
                description = "https://placehold.co" + file.getOriginalFilename();
            }

            Long memberId = 1L; // 테스트용 임시 회원 고정 식별 번호
            itemService.createItem(title, description, price, categoryId, memberId);

            return ResponseEntity.ok().build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    // 카테고리 수정
    @PutMapping("/{categoryId}")
    public ResponseEntity<Void> updateCategory(
            @PathVariable("categoryId") Long categoryId,
            @RequestBody Map<String, String> request) {

        String newName = request.get("name");
        categoryService.updateCategory(categoryId, newName);
        return ResponseEntity.ok().build();
    }

    // 카테고리 삭제
    @DeleteMapping("/{categoryId}")
    public ResponseEntity<Void> deleteCategory(@PathVariable("categoryId") Long categoryId) {
        categoryService.deleteCategory(categoryId);
        return ResponseEntity.ok().build();
    }
}

