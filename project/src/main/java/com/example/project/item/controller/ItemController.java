package com.example.project.item.controller;
import lombok.RequiredArgsConstructor;
import com.example.project.item.service.ItemService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/items")

public class ItemController {

    private final ItemService itemService;

    @GetMapping("/item/{id}")
    public String showItemDetail(@PathVariable("id") Long id, Model model) {

        model.addAttribute("itemId", id);
        model.addAttribute("itemTitle", "테스트 아이템 " + id);
        model.addAttribute("itemPrice", 15000);
        model.addAttribute("itemDescription", "쉐어 플랫폼의 " + id + "번 아이템입니다.");

        return "item/ItemDetail";
    }
    @PostMapping("/add")
    public String createItem(@RequestParam("title") String title,
                             @RequestParam("description") String description,
                             @RequestParam("price") Integer price,
                             @RequestParam("categoryId") Long categoryId) {

        //  서비스의 등록
        Long itemId = itemService.createItem(title, description, price, categoryId);

        return "redirect:/items/item/" + itemId;
    }
}