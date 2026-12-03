package com.example.project.item.controller;

import com.example.project.member.entity.MemberEntity;
import lombok.RequiredArgsConstructor;
import com.example.project.item.service.ItemService;
import com.example.project.item.entity.ItemEntity;
import com.example.project.item.dto.ItemForm;
import com.example.project.item.service.CategoryService;
import java.time.LocalDate;
import org.springframework.validation.BindingResult;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import com.example.project.member.service.MemberService;
import com.example.project.review.service.ReviewService;
import com.example.project.favorite.service.FavoriteService;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/items")

public class ItemController {

    private final ItemService itemService;
    private final MemberService memberService;
    private final ReviewService reviewService;
    private final FavoriteService favoriteService;
    private final CategoryService categoryService;

    // 등록·수정 화면에서도 공통 헤더를 그대로 사용합니다.
    @ModelAttribute("headerMember")
    public MemberEntity headerMember(Principal principal) {
        return principal == null ? null : memberService.findByUsername(principal.getName());
    }

    @GetMapping("/item/{id}")
    public String showItemDetail(
            @PathVariable("id") Long id,
            Model model,
            Principal principal) {

        ItemEntity item = itemService.findDetailById(id);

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

        return "item/itemDetail";
    }

    @GetMapping("/new")
    public String createForm(Principal principal, Model model) {
        if (principal == null) return "redirect:/member/login";
        model.addAttribute("itemForm", new ItemForm());
        prepareCreateForm(model);
        return "item/itemRegister";
    }

    private void prepareCreateForm(Model model) {
        model.addAttribute("categories", categoryService.findAllCategories());
        model.addAttribute("today", LocalDate.now());
    }

    // fetch·JSON 대신 일반 multipart 폼을 받아 저장한 후 상세 화면으로 이동합니다.
    @PostMapping("/add")
    public String createItem(@ModelAttribute("itemForm") ItemForm form, BindingResult binding,
                             Principal principal, Model model) {
        if (principal == null) return "redirect:/member/login";
        prepareCreateForm(model);
        if (binding.hasErrors()) {
            model.addAttribute("error", "가격과 날짜의 입력 형식을 확인해 주세요. 사진은 다시 선택해 주세요.");
            return "item/itemRegister";
        }
        try {
            MemberEntity member = memberService.findByUsername(principal.getName());
            Long itemId = itemService.createItem(form.getTitle(), form.getDescription(), form.getPrice(),
                    form.getCategoryId(), member.getId(), form.getAvailableFrom(), form.getAvailableUntil(), form.getImage());
            return "redirect:/items/item/" + itemId;
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage() + " 사진은 다시 선택해 주세요.");
            return "item/itemRegister";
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
        return "item/itemList";
    }

    @GetMapping("/item/{id}/edit")
    public String showEditForm(@PathVariable("id") Long id, Model model, Principal principal) {
        if (principal == null || !itemService.isOwner(id, principal.getName())) {
            return "redirect:/items/item/" + id;
        }
        model.addAttribute("itemId", id);
        model.addAttribute("item", itemService.findById(id));
        model.addAttribute("itemForm", ItemForm.from(itemService.findById(id)));
        model.addAttribute("today", LocalDate.now());
        return "item/itemEditForm";
    }

    @PostMapping("/item/{id}/edit")
    public String updateItem(@PathVariable("id") Long id,
                             @ModelAttribute("itemForm") ItemForm form, BindingResult binding,
                             Principal principal, Model model) {
        if (principal == null || !itemService.isOwner(id, principal.getName())) {
            return "redirect:/items/item/" + id;
        }
        model.addAttribute("itemId", id);
        model.addAttribute("item", itemService.findById(id));
        model.addAttribute("today", LocalDate.now());
        if (binding.hasErrors()) {
            model.addAttribute("error", "가격과 날짜의 입력 형식을 확인해 주세요.");
            return "item/itemEditForm";
        }
        try {
            itemService.updateItem(id, form.getTitle(), form.getDescription(), form.getPrice(),
                    form.getAvailableFrom(), form.getAvailableUntil());
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "item/itemEditForm";
        }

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
