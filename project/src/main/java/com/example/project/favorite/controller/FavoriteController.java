package com.example.project.favorite.controller;

import com.example.project.item.service.CategoryService;
import com.example.project.favorite.service.FavoriteService;
import com.example.project.member.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
@RequestMapping("/member/me/favorites")
public class FavoriteController {
    private final FavoriteService favoriteService;
    private final MemberService memberService;
    private final CategoryService categoryService;

    @GetMapping
    public String list(@RequestParam(required = false) Long categoryId, Principal principal, Model model) {
        // 1. 로그인 회원의 찜 목록을 카테고리별로 조회해 Thymeleaf에 전달합니다.
        model.addAttribute("headerMember", memberService.findByUsername(principal.getName()));
        model.addAttribute("items", favoriteService.getFavorites(principal.getName(), categoryId));
        model.addAttribute("categories", categoryService.findAllCategories());
        model.addAttribute("selectedCategoryId", categoryId);
        return "favorite/myFavorites";
    }

    @PostMapping("/{itemId}")
    public String add(@PathVariable Long itemId, Principal principal) {
        favoriteService.addFavorite(principal.getName(), itemId);
        return "redirect:/items/item/" + itemId;
    }

    @PostMapping("/{itemId}/delete")
    public String remove(@PathVariable Long itemId, Principal principal,
                         @RequestParam(defaultValue = "false") boolean fromList,
                         @RequestParam(required = false) Long categoryId,
                         org.springframework.web.servlet.mvc.support.RedirectAttributes redirect) {
        favoriteService.removeFavorite(principal.getName(), itemId);
        // 2. 찜 목록에서 해제했다면 같은 카테고리 목록으로 돌아갑니다.
        if (fromList) {
            if (categoryId != null) redirect.addAttribute("categoryId", categoryId);
            return "redirect:/member/me/favorites";
        }
        return "redirect:/items/item/" + itemId;
    }
}
