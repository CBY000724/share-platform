package com.example.project.admin.controller;

import com.example.project.admin.service.AdminService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final AdminService service;

    public AdminController(AdminService service) {
        this.service = service;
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
