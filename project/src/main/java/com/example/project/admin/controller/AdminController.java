package com.example.project.admin.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.security.Principal;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import lombok.RequiredArgsConstructor;

import com.example.project.admin.service.AdminService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin")
public class AdminController {
    private final AdminService service;


    @PostMapping("/members/{id}/suspend")
    public String suspend(@PathVariable Long id,
                          @RequestParam int days, @RequestParam String reason,
                          Principal principal,
                          RedirectAttributes flash) {
        try {
            service.suspendMember(id, days, reason, principal.getName());
            flash.addFlashAttribute("message", "회원 이용 정지를 적용했습니다.");
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin#members";
    }

    @PostMapping("/members/{id}/release")
    public String release(@PathVariable Long id,
                          Principal principal,
                          RedirectAttributes flash) {
        try {
            service.releaseSuspension(id, principal.getName());
            flash.addFlashAttribute("message", "회원 이용 정지를 해제했습니다.");
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin#members";
    }

    @GetMapping({"", "/"})
    public String index(@RequestParam(defaultValue = "") String keyword, Model model) {
        // /admin 주소의 관리자 권한 확인은 SecurityConfig가 먼저 수행합니다.
        model.addAttribute("keyword", keyword.trim());
        model.addAttribute("memberCount", service.countMembers());
        model.addAttribute("rentalCount", service.countRentals());
        model.addAttribute("members", service.findMembers(keyword));
        model.addAttribute("rentals", service.findRentals());
        return "admin/index";
    }
}
