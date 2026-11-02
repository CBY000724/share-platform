package com.example.project.item.controller;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/items")

public class ItemController {

    @GetMapping("/item/{id}")
    public String showItemDetail(@PathVariable("id") Long id, Model model) {

        model.addAttribute("itemId", id);
        model.addAttribute("itemTitle", "테스트 아이템 " + id);
        model.addAttribute("itemPrice", 15000);
        model.addAttribute("itemDescription", "쉐어 플랫폼의 " + id + "번 아이템입니다.");

        return "item/ItemDetail";
    }
}