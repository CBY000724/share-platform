package com.example.project.home.controller;

import com.example.project.member.entity.MemberEntity;
import com.example.project.member.service.MemberService;
import java.security.Principal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class HomeController {
    private final MemberService memberService;

    @GetMapping("/")
    public String home(Principal principal, Model model) {
        // 로그인한 경우에만 기존 회원 조회 기능으로 닉네임과 권한을 가져옵니다.
        MemberEntity member = null;
        if (principal != null) {
            member = memberService.findByUsername(principal.getName());
        }
        model.addAttribute("member", member);
        return "home/index";
    }
}
