
package com.example.project.member.controller;

import com.example.project.member.service.MemberService;
import com.example.project.member.service.ProfileImageProcessor;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.UUID;

@Controller
@RequestMapping("/member")
public class MemberController {

    private final MemberService service;
    private final ProfileImageProcessor images;

    public MemberController(MemberService service, ProfileImageProcessor images) {
        this.service = service;
        this.images = images;
    }

    @ModelAttribute("csrfToken")
    public String csrfToken(HttpSession session) {
        if (session.getAttribute("csrfToken") == null) {
            session.setAttribute("csrfToken", UUID.randomUUID().toString());
        }
        return (String) session.getAttribute("csrfToken");
    }

    @GetMapping("/signup")
    public String signupForm() {
        return "member/signup";
    }

    @PostMapping("/signup")
    public String signup(@RequestParam String username,
                         @RequestParam String password,
                         @RequestParam String name,
                         @RequestParam String email,
                         @RequestParam String csrfToken,
                         HttpSession session,
                         RedirectAttributes flash) {

        checkCsrf(session, csrfToken);

        try {
            service.signup(username, password, name, email);
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
            return "redirect:/member/signup";
        } catch (DataIntegrityViolationException e) {
            flash.addFlashAttribute("error", "이미 사용 중인 아이디입니다.");
            return "redirect:/member/signup";
        }

        flash.addFlashAttribute("message", "가입했습니다. 로그인해 주세요.");
        return "redirect:/member/login";
    }

    @GetMapping("/login")
    public String loginForm() {
        return "member/login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        @RequestParam String csrfToken,
                        HttpServletRequest request,
                        RedirectAttributes flash) {

        HttpSession session = request.getSession();
        checkCsrf(session, csrfToken);

        try {
            Long id = service.login(username, password).getId();
            request.changeSessionId();
            session.setAttribute("memberId", id);
            session.setAttribute("csrfToken", UUID.randomUUID().toString());
            return "redirect:/member/me";
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
            return "redirect:/member/login";
        }
    }

    @GetMapping("/me")
    public String me(HttpSession session, Model model) {
        if (memberId(session) == null) {
            return "redirect:/member/login";
        }

        model.addAttribute("member", service.find(memberId(session)));
        return "member/me";
    }

    @GetMapping("/me/edit")
    public String editForm(HttpSession session, Model model) {
        if (memberId(session) == null) {
            return "redirect:/member/login";
        }

        model.addAttribute("member", service.find(memberId(session)));
        return "member/edit";
    }

    @PostMapping("/me/edit")
    public String edit(@RequestParam String name,
                       @RequestParam String email,
                       @RequestParam String csrfToken,
                       HttpSession session,
                       RedirectAttributes flash) {

        checkCsrf(session, csrfToken);

        if (memberId(session) == null) {
            return "redirect:/member/login";
        }

        try {
            service.update(memberId(session), name, email);
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
            return "redirect:/member/me/edit";
        }

        flash.addFlashAttribute("message", "회원 정보를 수정했습니다.");
        return "redirect:/member/me";
    }

    @PostMapping("/me/delete")
    public String delete(@RequestParam String password,
                         @RequestParam String csrfToken,
                         HttpSession session,
                         RedirectAttributes flash) {

        checkCsrf(session, csrfToken);

        if (memberId(session) == null) {
            return "redirect:/member/login";
        }

        try {
            service.delete(memberId(session), password);
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
            return "redirect:/member/me";
        }

        session.invalidate();
        flash.addFlashAttribute("message", "탈퇴 처리가 완료되었습니다.");
        return "redirect:/member/login";
    }

    @PostMapping("/logout")
    public String logout(@RequestParam String csrfToken,
                         HttpSession session) {

        checkCsrf(session, csrfToken);
        session.invalidate();
        return "redirect:/member/login";
    }

    // 프로필 이미지 조회
    @GetMapping("/me/profile-image")
    @ResponseBody
    public ResponseEntity<byte[]> profileImage(HttpSession session) {

        Long id = memberId(session);

        if (id == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        byte[] image = service.profileImage(id);

        if (image == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .header("Cache-Control", "no-store")
                .header("X-Content-Type-Options", "nosniff")
                .body(image);
    }

    // 프로필 이미지 업로드
    @PostMapping("/me/profile-image")
    public String uploadProfileImage(@RequestParam MultipartFile image,
                                     @RequestParam String csrfToken,
                                     HttpSession session,
                                     RedirectAttributes flash) {

        checkCsrf(session, csrfToken);

        if (memberId(session) == null) {
            return "redirect:/member/login";
        }

        try {
            service.changeProfileImage(memberId(session), images.process(image));
            flash.addFlashAttribute("message", "프로필 이미지를 변경했습니다.");
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/member/me";
    }

    // 프로필 이미지 삭제
    @PostMapping("/me/profile-image/delete")
    public String deleteProfileImage(@RequestParam String csrfToken,
                                     HttpSession session,
                                     RedirectAttributes flash) {

        checkCsrf(session, csrfToken);

        if (memberId(session) == null) {
            return "redirect:/member/login";
        }

        service.changeProfileImage(memberId(session), null);
        flash.addFlashAttribute("message", "기본 프로필로 변경했습니다.");

        return "redirect:/member/me";
    }

    // 이미지 용량 초과 처리
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String uploadTooLarge(RedirectAttributes flash) {

        flash.addFlashAttribute("error", "이미지는 2MB 이하로 선택해 주세요.");
        return "redirect:/member/me";
    }

    private Long memberId(HttpSession session) {
        return (Long) session.getAttribute("memberId");
    }

    private void checkCsrf(HttpSession session, String token) {
        if (!token.equals(session.getAttribute("csrfToken"))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
    }
}
