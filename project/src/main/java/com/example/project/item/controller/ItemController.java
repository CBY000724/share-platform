package com.example.project.item.controller;

import com.example.project.member.entity.MemberEntity;
import lombok.RequiredArgsConstructor;
import com.example.project.item.service.ItemService;
import com.example.project.item.entity.ItemEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import org.springframework.web.multipart.MultipartFile;
import com.example.project.member.service.MemberService;
import com.example.project.review.service.ReviewService;
import com.example.project.review.favorite.service.FavoriteService;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/items")

public class ItemController {

    private final ItemService itemService;
    private final MemberService memberService;
    private final ReviewService reviewService;
    private final FavoriteService favoriteService;

    @GetMapping("/item/{id}")
    public String showItemDetail(
            @PathVariable("id") Long id,
            Model model,
            Principal principal) {

        ItemEntity item = itemService.findById(id);

        // 상품 등록자 확인
        boolean owner = principal != null
                && itemService.isOwner(id, principal.getName());

        // 관리자도 수정/삭제할 수 있도록 확인
        boolean admin = false;
        if (principal != null) {
            admin = "ADMIN".equals(memberService.findByUsername(principal.getName()).getRole());
        }
        model.addAttribute("canManage", owner || admin);
        // 찜 상태 확인
        Boolean favorite = null;

        if (principal != null) {
            favorite = favoriteService.isFavorite(principal.getName(), id);
        }

        model.addAttribute("item", item);
        model.addAttribute("owner", owner);
        model.addAttribute("favorite", favorite);
        model.addAttribute("itemId", id);

        // 리뷰 요약 정보
        model.addAttribute("reviewSummary",
                reviewService.getReviewSummary(id));

        return "item/ItemDetail";
    }

    @PostMapping("/add")
    @ResponseBody
    public ResponseEntity<?> createItem(
            @RequestParam("title") String title,
            @RequestParam("description") String description,
            @RequestParam("price") Integer price,
            @RequestParam("categoryId") Long categoryId,
            @RequestParam(value = "image", required = false) MultipartFile image,
            Principal principal) {

        if (principal == null) {
            System.out.println("로그인 정보가 없습니다!");
            return ResponseEntity.status(401).body("로그인이 필요합니다.");
        }

        System.out.println("로그인 사용자: " + principal.getName());

        MemberEntity member = memberService.findByUsername(principal.getName());

        try {
            Long itemId = itemService.createItem(
                    title, description, price, categoryId, member.getId(), image);
            return ResponseEntity.ok(itemId);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping
    public String showItemList(@RequestParam(value = "keyword", required = false) String keyword, Model model, Principal principal) {
        MemberEntity member = null;
        if (principal != null) {
            member = memberService.findByUsername(principal.getName());
        }
        model.addAttribute("headerMember", member);
        List<ItemEntity> items;

        if (keyword != null && !keyword.trim().isEmpty()) {
            items = itemService.findItemsByTitle(keyword.trim());
            model.addAttribute("keyword", keyword.trim());
        } else {
            items = itemService.findAllItems();
        }

        model.addAttribute("items", items);
        return "item/ItemList";
    }

    @GetMapping("/item/{id}/edit")
    public String showEditForm(@PathVariable("id") Long id, Model model, Principal principal) {
        if (principal == null || !itemService.isOwner(id, principal.getName())) {
            return "redirect:/items/item/" + id;
        }
        model.addAttribute("itemId", id);
        model.addAttribute("item", itemService.findById(id));
        return "item/itemEditForm";
    }

    @PostMapping("/item/{id}/edit")
    public String updateItem(@PathVariable("id") Long id,
                             @RequestParam("title") String title,
                             @RequestParam("description") String description,
                             @RequestParam("price") Integer price,
                             Principal principal) {
        if (principal == null || !itemService.isOwner(id, principal.getName())) {
            return "redirect:/items/item/" + id;
        }
        itemService.updateItem(id, title, description, price);

        return "redirect:/items/item/" + id;
    }

    @PostMapping("/item/{id}/delete")
    public String deleteItem(@PathVariable("id") Long id, Principal principal) {
        if (principal == null || !itemService.isOwner(id, principal.getName())) {
            return "redirect:/items/item/" + id;
        }
        itemService.deleteItem(id);
        return "redirect:/items";
    }
}