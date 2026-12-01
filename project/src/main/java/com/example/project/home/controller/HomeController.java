package com.example.project.home.controller;

import com.example.project.member.entity.MemberEntity;
import com.example.project.member.service.MemberService;
import java.security.Principal;
import com.example.project.item.entity.CategoryEntity;
import com.example.project.item.service.CategoryService;
import com.example.project.item.service.ItemService;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class HomeController {
    private final MemberService memberService;
    private final CategoryService categoryService;
    private final ItemService itemService;

    @GetMapping("/")
    public String home(Principal principal, Model model) {
        // 로그인한 경우에만 기존 회원 조회 기능으로 닉네임과 권한을 가져옵니다.
        MemberEntity member = null;
        if (principal != null) {
            member = memberService.findByUsername(principal.getName());
        }
        List<CategoryEntity> categories = categoryService.findAllCategories();
        Map<String, String> categoryIcons = new HashMap<>();
        for (CategoryEntity category : categories) {
            categoryIcons.put(category.getName(), categoryIcon(category.getName()));
        }
        model.addAttribute("categories", categories);
        model.addAttribute("categoryIcons", categoryIcons);
        model.addAttribute("member", member);
        // 기존 물품 조회 기능으로 등록 번호가 큰 최신 물품 4개만 가져옵니다.
        model.addAttribute("recentItems", itemService.findAllItemList(
                PageRequest.of(0, 4, Sort.by("id").descending())));
        return "home/index";
    }

    @GetMapping("/browse/{categoryId}")
    public String categoryItems(@PathVariable Long categoryId,
                                @RequestParam(defaultValue = "0") int page, Model model) {
        if (page < 0 || page > 100000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "페이지 번호를 확인하세요.");
        }
        CategoryEntity category = null;
        for (CategoryEntity candidate : categoryService.findAllCategories()) {
            if (candidate.getId().equals(categoryId)) {
                category = candidate;
                break;
            }
        }
        if (category == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "카테고리가 없습니다.");
        // 기존 Service의 조회 메서드를 재사용합니다. 연관 회원 정보는 화면에 출력하지 않습니다.
        List<com.example.project.item.entity.ItemEntity> items = itemService.findItemsByCategoryWithPaging(categoryId,
                PageRequest.of(page, 12, Sort.by("id").descending()));
        model.addAttribute("category", category);
        model.addAttribute("categoryIcon", categoryIcon(category.getName()));
        model.addAttribute("items", items);
        model.addAttribute("page", page);
        model.addAttribute("hasNext", items.size() == 12);
        return "home/category";
    }

    // 카테고리 이름에 따라 프로젝트 안의 SVG 이미지 경로를 선택합니다.
    private String categoryIcon(String name) {
        if (name.contains("캠핑") || name.contains("아웃도어")) return "/images/categories/camping.svg";
        if (name.contains("카메라")) return "/images/categories/camera.svg";
        if (name.contains("음향")) return "/images/categories/audio.svg";
        if (name.contains("가전") || name.contains("전자")) return "/images/categories/electronics.svg";
        if (name.contains("생활") || name.contains("가구")) return "/images/categories/furniture.svg";
        if (name.contains("스포츠") || name.contains("레저")) return "/images/categories/sports.svg";
        if (name.contains("도서") || name.contains("취미")) return "/images/categories/books.svg";
        return "/images/categories/etc.svg";
    }
}
