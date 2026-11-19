package com.example.project.review.favorite.controller;

import com.example.project.review.favorite.service.FavoriteService;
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

    @GetMapping
    public String list(Principal principal, Model model) {
        model.addAttribute("headerMember", memberService.findByUsername(principal.getName()));
        model.addAttribute("items", favoriteService.getFavorites(principal.getName()));
        return "review/favorite/list";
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
