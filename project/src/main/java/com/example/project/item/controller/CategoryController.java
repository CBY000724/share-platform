package com.example.project.item.controller;
import com.example.project.item.entity.CategoryEntity;
import com.example.project.item.entity.ItemEntity;
import com.example.project.item.service.CategoryService;
import com.example.project.item.service.ItemService;
import com.example.project.member.entity.MemberEntity;
import com.example.project.member.service.MemberService;
import java.security.Principal;

import org.springframework.data.web.PageableDefault;
import org.springframework.ui.Model;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import com.example.project.item.dto.itemListDto;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;
    private final ItemService itemService;
    private final MemberService memberService;

    @GetMapping("/category-page")
    public String showCategoryPage(Principal principal, Model model) {
        // 비로그인이면 null, 로그인했다면 DB에서 조회한 회원을 헤더에 전달합니다.
        MemberEntity member = null;
        if (principal != null) {
            member = memberService.findByUsername(principal.getName());
        }
        model.addAttribute("headerMember", member);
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
    public ResponseEntity<List<itemListDto>> getItemsByCategory(
            @PathVariable("categoryId") Long categoryId,
            @RequestParam(value = "page", defaultValue = "0") int page) {

        if (page < 0) {
            return ResponseEntity.badRequest().build();
        }

        Pageable pageable = PageRequest.of(
                page, 3, Sort.by("id").descending()
        );

        List<itemListDto> items =
                itemService.findItemList(categoryId, pageable);

        return ResponseEntity.ok(items);
    }
    @GetMapping("all/items")
    @ResponseBody
    public List<itemListDto> getAllItems(
            @PageableDefault(size = 12, sort= "id",direction = Sort.Direction.DESC) Pageable pageable) {
        return itemService.findAllItemList(pageable);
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

