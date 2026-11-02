package com.example.project.member.controller;

import com.example.project.member.service.MemberService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.UUID;

@Controller
@RequestMapping("/member")
public class MemberController {
    private final MemberService service;
    public MemberController(MemberService service) { this.service = service; }

    @ModelAttribute("csrfToken")
    public String csrfToken(HttpSession session) {
        if (session.getAttribute("csrfToken") == null)
            session.setAttribute("csrfToken", UUID.randomUUID().toString());
        return (String) session.getAttribute("csrfToken");
    }
    @GetMapping("/signup")
    public String signupForm() {
        return "member/signup"; }
    @PostMapping("/signup")
    public String signup(@RequestParam String username, @RequestParam String password,
                         @RequestParam String name, @RequestParam String email,
                         @RequestParam String csrfToken, HttpSession session, RedirectAttributes flash) {
        checkCsrf(session, csrfToken);
        try { service.signup(username, password, name, email); }
        catch (IllegalArgumentException e) { flash.addFlashAttribute("error",
                e.getMessage());
            return "redirect:/member/signup"; }
        catch (DataIntegrityViolationException e) { flash.addFlashAttribute("error",
                "이미 사용 중인 아이디입니다.");
            return "redirect:/member/signup"; }
        flash.addFlashAttribute("message", "가입했습니다. 로그인해 주세요.");
        return "redirect:/member/login";
    }
    @GetMapping("/login") public String loginForm() { return "member/login"; }
    @PostMapping("/login")
    public String login(@RequestParam String username, @RequestParam String password,
                        @RequestParam String csrfToken, HttpServletRequest request, RedirectAttributes flash) {
        HttpSession session = request.getSession(); checkCsrf(session, csrfToken);
        try {
            Long id = service.login(username, password).getId();
            request.changeSessionId(); session.setAttribute("memberId", id);
            session.setAttribute("csrfToken", UUID.randomUUID().toString());
            return "redirect:/member/me";
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
            return "redirect:/member/login";
        }
    }
    @GetMapping("/me")
    public String me(HttpSession session, Model model) {
        if (memberId(session) == null)
            return "redirect:/member/login";
        model.addAttribute("member", service.find(memberId(session)));
        return "member/me";
    }
    @GetMapping("/me/edit")
    public String editForm(HttpSession session, Model model) {
        if (memberId(session) == null)
            return "redirect:/member/login";
        model.addAttribute("member", service.find(memberId(session)));
        return "member/edit";
    }
    @PostMapping("/me/edit")
    public String edit(@RequestParam String name, @RequestParam String email,
                       @RequestParam String csrfToken, HttpSession session, RedirectAttributes flash) {
        checkCsrf(session, csrfToken);
        if (memberId(session) == null)
            return "redirect:/member/login";
        try { service.update(memberId(session), name, email); }
        catch (IllegalArgumentException e)
        { flash.addFlashAttribute("error", e.getMessage());
            return "redirect:/member/me/edit"; }
        flash.addFlashAttribute("message", "회원 정보를 수정했습니다.");
        return "redirect:/member/me";
    }
    @PostMapping("/me/delete")
    public String delete(@RequestParam String password,
                         @RequestParam String csrfToken, HttpSession session, RedirectAttributes flash) {
        checkCsrf(session, csrfToken);
        if (memberId(session) == null)
            return "redirect:/member/login";
        try { service.delete(memberId(session), password); }
        catch (IllegalArgumentException e) { flash.addFlashAttribute("error", e.getMessage());
            return "redirect:/member/me"; }
        session.invalidate(); flash.addFlashAttribute("message",
                "탈퇴 처리가 완료되었습니다.");
        return "redirect:/member/login";
    }
    @PostMapping("/logout")
    public String logout(@RequestParam String csrfToken, HttpSession session) {
        checkCsrf(session, csrfToken); session.invalidate();
        return "redirect:/member/login";
    }
    private Long memberId(HttpSession session) {
        return (Long) session.getAttribute("memberId"); }

    private void checkCsrf(HttpSession session, String token) {
        if (!token.equals(session.getAttribute("csrfToken")))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }
}
