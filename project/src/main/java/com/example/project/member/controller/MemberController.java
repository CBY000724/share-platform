package com.example.project.member.controller;

import com.example.project.member.service.MemberService;
import com.example.project.member.entity.MemberEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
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

    // Controller는 요청을 받고 실제 회원 처리는 Service에 맡깁니다.
    public MemberController(MemberService service) {
        this.service = service;
    }

    @ModelAttribute("csrfToken")
    public String csrfToken(HttpSession session) {
        // 요청 위조를 검사할 토큰이 없으면 만들어 세션에 보관합니다.
        if (session.getAttribute("csrfToken") == null) {
            String token = UUID.randomUUID().toString();
            session.setAttribute("csrfToken", token);
        }
        return (String) session.getAttribute("csrfToken");
    }

    // 회원가입 화면
    @GetMapping("/signup")
    public String signupForm() {
        return "member/signup";
    }

    // 회원가입 처리
    @PostMapping("/signup")
    public String signup(@RequestParam String username, @RequestParam String password,
                         @RequestParam String name, @RequestParam String email,
                         @RequestParam String csrfToken, HttpSession session, RedirectAttributes flash) {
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

    // 로그인 화면
    @GetMapping("/login")
    public String loginForm() {
        return "member/login";
    }

    // 로그인 성공 후 세션에 회원 ID 저장
    @PostMapping("/login")
    public String login(@RequestParam String username, @RequestParam String password,
                        @RequestParam String csrfToken, HttpServletRequest request, RedirectAttributes flash) {
        HttpSession session = request.getSession();
        checkCsrf(session, csrfToken);
        try {
            MemberEntity member = service.login(username, password);
            Long id = member.getId();

            // 로그인 전에 사용한 세션 ID를 새 값으로 갱신합니다.
            request.changeSessionId();
            session.setAttribute("memberId", id);
            session.setAttribute("csrfToken", UUID.randomUUID().toString());
            return "redirect:/member/me";
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
            return "redirect:/member/login";
        }
    }
    // 로그인 회원의 마이페이지 조회
    @GetMapping("/me")
    public String me(HttpSession session, Model model) {
        Long id = memberId(session);
        if (id == null) {
            return "redirect:/member/login";
        }
        MemberEntity member = service.find(id);
        model.addAttribute("member", member);
        return "member/me";
    }

    // 회원 정보 수정 화면
    @GetMapping("/me/edit")
    public String editForm(HttpSession session, Model model) {
        Long id = memberId(session);
        if (id == null) {
            return "redirect:/member/login";
        }
        MemberEntity member = service.find(id);
        model.addAttribute("member", member);
        return "member/edit";
    }

    // 이름과 이메일 수정
    @PostMapping("/me/edit")
    public String edit(@RequestParam String name, @RequestParam String email,
                       @RequestParam String csrfToken, HttpSession session, RedirectAttributes flash) {
        checkCsrf(session, csrfToken);
        Long id = memberId(session);
        if (id == null) {
            return "redirect:/member/login";
        }
        try {
            service.update(id, name, email);
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
            return "redirect:/member/me/edit";
        }
        flash.addFlashAttribute("message", "회원 정보를 수정했습니다.");
        return "redirect:/member/me";
    }

    // 비밀번호 확인 후 회원 탈퇴
    @PostMapping("/me/delete")
    public String delete(@RequestParam String password,
                         @RequestParam String csrfToken, HttpSession session, RedirectAttributes flash) {
        checkCsrf(session, csrfToken);
        Long id = memberId(session);
        if (id == null) {
            return "redirect:/member/login";
        }
        try {
            service.delete(id, password);
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
            return "redirect:/member/me";
        }
        session.invalidate();
        flash.addFlashAttribute("message", "탈퇴 처리가 완료되었습니다.");
        return "redirect:/member/login";
    }

    // 현재 세션을 종료하여 로그아웃
    @PostMapping("/logout")
    public String logout(@RequestParam String csrfToken, HttpSession session) {
        checkCsrf(session, csrfToken);
        session.invalidate();
        return "redirect:/member/login";
    }

    // 로그인 회원의 이미지를 PNG 응답으로 전달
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
        return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG)
                .header("Cache-Control", "no-store")
                .header("X-Content-Type-Options", "nosniff").body(image);
    }

    // 프로필 이미지 업로드
    @PostMapping("/me/profile-image")
    public String uploadProfileImage(@RequestParam MultipartFile image, @RequestParam String csrfToken,
                                     HttpSession session, RedirectAttributes flash) {
        checkCsrf(session, csrfToken);
        Long id = memberId(session);
        if (id == null) {
            return "redirect:/member/login";
        }
        try {
            service.uploadProfileImage(id, image);
            flash.addFlashAttribute("message", "프로필 이미지를 변경했습니다.");
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/member/me";
    }

    // 이미지를 삭제하고 기본 프로필로 복원
    @PostMapping("/me/profile-image/delete")
    public String deleteProfileImage(@RequestParam String csrfToken, HttpSession session, RedirectAttributes flash) {
        checkCsrf(session, csrfToken);
        Long id = memberId(session);
        if (id == null) {
            return "redirect:/member/login";
        }
        service.deleteProfileImage(id);
        flash.addFlashAttribute("message", "기본 프로필로 변경했습니다.");
        return "redirect:/member/me";
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String uploadTooLarge(RedirectAttributes flash) {
        flash.addFlashAttribute("error", "이미지는 2MB 이하로 선택해 주세요.");
        return "redirect:/member/me";
    }

    private Long memberId(HttpSession session) {
        return (Long) session.getAttribute("memberId");
    }

    private void checkCsrf(HttpSession session, String token) {
        String savedToken = (String) session.getAttribute("csrfToken");
        if (token == null || !token.equals(savedToken)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
    }
}
