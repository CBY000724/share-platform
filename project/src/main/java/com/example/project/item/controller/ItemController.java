package com.example.project.item.controller;

import lombok.RequiredArgsConstructor;
import com.example.project.item.service.ItemService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import com.example.project.item.dto.ItemViewDto;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/items")

public class ItemController {

    private final ItemService itemService;

    @GetMapping("/item/{id}")
    public String showItemDetail(@PathVariable("id") Long id, Principal principal, Model model) {

        ItemViewDto item = itemService.findItemForView(id);
        model.addAttribute("item", item);
        model.addAttribute("canManage", itemService.canManage(id, principal == null ? null : principal.getName()));

        return "item/ItemDetail";
    }
    @PostMapping("/add")
    public String createItem(@RequestParam String title, @RequestParam(defaultValue = "") String description,
                             @RequestParam Integer price, @RequestParam Long categoryId,
                             @RequestParam(required = false) MultipartFile file, Principal principal,
                             RedirectAttributes flash) {
        if (principal == null) {
            return "redirect:/member/login";
        }
        Long itemId = itemService.createItemWithImage(title, description, price, categoryId, principal.getName(), file);
        flash.addFlashAttribute("message", "물품을 등록했습니다.");
        return "redirect:/items/item/" + itemId;
    }

    @GetMapping
    public String showItemList(@RequestParam(value = "keyword", required = false) String keyword, Model model) {
        model.addAttribute("items", itemService.findItemsForView(keyword));
        model.addAttribute("keyword", keyword == null ? "" : keyword.trim());
        return "item/ItemList";
    }
    @GetMapping("/item/{id}/edit")
    public String showEditForm(@PathVariable("id") Long id, Principal principal, Model model) {
        itemService.checkOwner(id, principal.getName());
        model.addAttribute("item", itemService.findItemForView(id));
        return "item/ItemEditForm";
    }

    @PostMapping("/item/{id}/edit")
    public String updateItem(@PathVariable("id") Long id,
                             @RequestParam("title") String title,
                             @RequestParam("description") String description,
                             @RequestParam("price") Integer price, Principal principal) {
         itemService.updateOwnedItem(id, title, description, price, principal.getName());

        return "redirect:/items/item/" + id;
    }

    @PostMapping("/item/{id}/delete")
    public String deleteItem(@PathVariable("id") Long id, Principal principal, RedirectAttributes flash) {
         try {
             itemService.deleteOwnedItem(id, principal.getName());
         } catch (DataIntegrityViolationException e) {
             flash.addFlashAttribute("error", "대여 또는 리뷰가 연결된 물품은 삭제할 수 없습니다.");
             return "redirect:/items/item/" + id;
         }
        return "redirect:/items";
    }

    @GetMapping("/item/{id}/image")
    public ResponseEntity<byte[]> image(@PathVariable Long id) {
        byte[] bytes = itemService.findImage(id);
        if (bytes == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG)
                .header("X-Content-Type-Options", "nosniff").body(bytes);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> invalidInput(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(e.getMessage());
    }
}
