package com.example.project.review.favorite.controller;

import com.example.project.item.service.CategoryService;
import com.example.project.item.entity.ItemEntity;
import com.example.project.review.favorite.service.FavoriteService;
import com.example.project.member.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/member/me/favorites")
public class FavoriteController {
    private final FavoriteService favoriteService;
    private final MemberService memberService;
    private final CategoryService categoryService;

    @GetMapping
    public String list(Principal principal, Model model) {
        return filterPage(null, principal, model);
    }

    @GetMapping(value = "/items", params = "view=html")
    public String filterPage(@RequestParam(name = "categoryId", required = false) Long categoryId,
                             Principal principal, Model model) {
        model.addAttribute("headerMember", memberService.findByUsername(principal.getName()));
        model.addAttribute("items", favoriteService.getFavorites(principal.getName(), categoryId));
        model.addAttribute("categories", categoryService.findAllCategories());
        model.addAttribute("selectedCategoryId", categoryId);
        return "review/favorite/list";
    }

    @GetMapping(value = "/items", params = "!view", produces = "application/json")
    @ResponseBody
    public List<Long> filter(@RequestParam(name = "categoryId", required = false) Long categoryId, Principal principal) {
        return favoriteService.getFavorites(principal.getName(), categoryId).stream()
                .map(ItemEntity::getId)
                .toList();
    }

    @PostMapping("/{itemId}")
    public String add(@PathVariable Long itemId, Principal principal) {
        favoriteService.addFavorite(principal.getName(), itemId);
        return "redirect:/items/item/" + itemId;
    }

    @PostMapping("/{itemId}/delete")
    public String remove(@PathVariable Long itemId, Principal principal) {
        favoriteService.removeFavorite(principal.getName(), itemId);
        return "redirect:/items/item/" + itemId;
    }
}
