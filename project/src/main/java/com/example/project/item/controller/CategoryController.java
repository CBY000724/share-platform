package com.example.project.item.controller;
import com.example.project.item.entity.CategoryEntity;
import com.example.project.item.service.CategoryService;
import com.example.project.item.service.ItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.security.Principal;
import org.springframework.ui.Model;
import com.example.project.item.dto.ItemViewDto;
import com.example.project.member.service.MemberService;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.dao.DataIntegrityViolationException;

@Controller
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;
    private final ItemService itemService;
    private final MemberService memberService;

    @GetMapping("/category-page")
    public String showCategoryPage(Principal principal, Model model) {
        Long memberId = null;
        boolean admin = false;
        if (principal != null) {
            com.example.project.member.entity.MemberEntity member = memberService.findByUsername(principal.getName());
            memberId = member.getId();
            admin = "ADMIN".equals(member.getRole());
        }
        model.addAttribute("currentMemberId", memberId);
        model.addAttribute("isAdmin", admin);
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
    public ResponseEntity<List<ItemViewDto>> getItemsByCategory(@PathVariable Long categoryId,
            @RequestParam(defaultValue = "0") int page) {
        return ResponseEntity.ok(itemService.findItemsByCategoryForView(categoryId, page));
    }

    @PostMapping("/items")
    public ResponseEntity<Long> createItem(@RequestParam String title, @RequestParam Integer price,
            @RequestParam Long categoryId, @RequestParam(defaultValue = "") String description,
            @RequestParam(required = false) MultipartFile file, Principal principal) {
        Long id = itemService.createItemWithImage(title, description, price, categoryId, principal.getName(), file);
        return ResponseEntity.ok(id);
    }

    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<Void> deleteItem(@PathVariable Long itemId, Principal principal) {
        itemService.deleteOwnedItem(itemId, principal.getName());
        return ResponseEntity.noContent().build();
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

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public ResponseEntity<String> invalidInput(RuntimeException e) {
        return ResponseEntity.badRequest().body(e.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<String> linkedData() {
        return ResponseEntity.status(409).body("대여·리뷰 등 연결된 데이터가 있어 삭제할 수 없습니다.");
    }
}
