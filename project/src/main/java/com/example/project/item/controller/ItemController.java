package com.example.project.item.controller;

import lombok.RequiredArgsConstructor;
import com.example.project.item.service.ItemService;
import com.example.project.item.entity.ItemEntity;
import com.example.project.review.service.ReviewService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/items")

public class ItemController {

    private final ItemService itemService;
    private final ReviewService reviewService;

    @GetMapping("/item/{id}")
    public String showItemDetail(@PathVariable("id") Long id, Model model) {

        ItemEntity item = itemService.findById(id);

        model.addAttribute("item", item);
        model.addAttribute("reviewSummary", reviewService.getReviewSummary(id));

        return "item/ItemDetail";
    }
    @PostMapping("/add")
    public String createItem(@RequestParam("title") String title,
                             @RequestParam("description") String description,
                             @RequestParam("price") Integer price,
                             @RequestParam("categoryId") Long categoryId,
                             @SessionAttribute(name = "loginMemberId", required = false) Long memberId) {
        if (memberId == null) {
            return "redirect:/login";
        }
        Long itemId = itemService.createItem(title, description, price, categoryId, memberId);

        return "redirect:/items/item/" + itemId;
    }

    @GetMapping
    public String showItemList(@RequestParam(value = "keyword", required = false) String keyword, Model model) {
        List<ItemEntity> items;

        if (keyword != null && !keyword.trim().isEmpty()) {
            items = itemService.findItemsByTitle(keyword);
            model.addAttribute("keyword", keyword);
        } else {
            items = itemService.findAllItems();
        }

        model.addAttribute("items", items);
        return "item/ItemList";
    }
    @GetMapping("/item/{id}/edit")
    public String showEditForm(@PathVariable("id") Long id, Model model) {
        model.addAttribute("itemId", id);
        return "item/ItemEditForm";
    }

    @PostMapping("/item/{id}/edit")
    public String updateItem(@PathVariable("id") Long id,
                             @RequestParam("title") String title,
                             @RequestParam("description") String description,
                             @RequestParam("price") Integer price) {
         itemService.updateItem(id, title, description, price);

        return "redirect:/items/item/" + id;
    }

    @PostMapping("/item/{id}/delete")
    public String deleteItem(@PathVariable("id") Long id) {
         itemService.deleteItem(id);
        return "redirect:/items";
    }
}
