package com.example.project.member.controller;

import lombok.RequiredArgsConstructor;
import com.example.project.member.service.MemberService;
import com.example.project.member.entity.MemberEntity;
import com.example.project.member.dto.MemberReviewDto;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.security.Principal;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;

@Controller
@RequiredArgsConstructor
@RequestMapping("/member")
public class MemberController {
    private final MemberService service;


    // 회원가입 화면
    @GetMapping("/signup")
    public String signupForm() {
        return "member/signup";
    }

    // 회원가입 처리
    @PostMapping("/signup")
    public String signup(@RequestParam String username, @RequestParam String password,
                         @RequestParam String name, @RequestParam String email,
                         RedirectAttributes flash) {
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

    // POST /member/login은 SecurityConfig에 지정한 Spring Security가 처리합니다.
    // 로그인 회원의 마이페이지 조회
    @GetMapping("/me")
    public String me(Principal principal, Model model) {
        if (principal == null) {
            return "redirect:/member/login";
        }
        // 로그인 아이디로 회원을 한 번만 조회합니다.
        MemberEntity member = service.findByUsername(principal.getName());
        Long id = member.getId();
        model.addAttribute("member", member);
        // 폼이나 URL의 회원 ID 대신 Security로 확인한 로그인 회원 ID를 사용합니다.
        List<MemberReviewDto> myReviews = service.findMyReviews(id);
        model.addAttribute("myReviews", myReviews);
        return "member/me";
    }

    // 회원 정보 수정 화면
    @GetMapping("/me/edit")
    public String editForm(Principal principal, Model model) {
        if (principal == null) {
            return "redirect:/member/login";
        }
        // 로그인 아이디로 회원을 한 번만 조회합니다.
        MemberEntity member = service.findByUsername(principal.getName());
        model.addAttribute("member", member);
        return "member/edit";
    }

    // 이름과 이메일 수정
    @PostMapping("/me/edit")
    public String edit(@RequestParam String name, @RequestParam String email,
                       Principal principal, RedirectAttributes flash) {
        Long id = memberId(principal);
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
    public String delete(@RequestParam String password, Principal principal,
                         HttpServletRequest request, HttpServletResponse response, RedirectAttributes flash) {
        Long id = memberId(principal);
        if (id == null) {
            return "redirect:/member/login";
        }
        try {
            service.delete(id, password);
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
            return "redirect:/member/me";
        }
        // 탈퇴 후 Security의 로그인 정보와 세션을 함께 종료합니다.
        SecurityContextLogoutHandler logoutHandler = new SecurityContextLogoutHandler();
        logoutHandler.logout(request, response, null);
        flash.addFlashAttribute("message", "탈퇴 처리가 완료되었습니다.");
        return "redirect:/member/login";
    }

    // POST /member/logout도 Spring Security가 처리합니다.

    // 로그인 회원의 이미지를 PNG 응답으로 전달
    @GetMapping("/me/profile-image")
    public ResponseEntity<byte[]> profileImage(Principal principal) {
        Long id = memberId(principal);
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
    public String uploadProfileImage(@RequestParam MultipartFile image, Principal principal, RedirectAttributes flash) {
        Long id = memberId(principal);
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
    public String deleteProfileImage(Principal principal, RedirectAttributes flash) {
        Long id = memberId(principal);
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

    private Long memberId(Principal principal) {
        if (principal == null) {
            return null;
        }
        // Principal은 Security가 확인한 로그인 사용자 정보입니다.
        MemberEntity member = service.findByUsername(principal.getName());
        return member.getId();
    }
}
