package com.example.project.member.controller;

import com.example.project.rental.service.*;
import lombok.RequiredArgsConstructor;
import jakarta.servlet.http.HttpSession;
import com.example.project.member.security.MemberLoginSuccessHandler;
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
    private final RentalSelectService rentalSelectService;


    // 회원가입 화면
    @GetMapping("/signup")
    public String signupForm() {
        return "member/signup";
    }

    // 회원가입 처리
    @PostMapping("/signup")
    public String signup(@RequestParam String username, @RequestParam String password,
                         @RequestParam(defaultValue = "") String passwordConfirm,
                         @RequestParam String name, @RequestParam String email,
                         RedirectAttributes flash) {
        try {
            service.signup(username, password, passwordConfirm, name, email);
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

    @GetMapping("/suspended")
    public String suspensionNotice(HttpServletRequest request, HttpServletResponse response, Model model) {
        response.setHeader("Cache-Control", "no-store");
        HttpSession session = request.getSession(false);
        Object id = session == null ? null : session.getAttribute(
                MemberLoginSuccessHandler.NOTICE_MEMBER_ID);
        if (!(id instanceof Long)) return "redirect:/member/login";
        MemberEntity member;
        try {
            member = service.find((Long) id);
        } catch (IllegalArgumentException e) {
            session.removeAttribute(MemberLoginSuccessHandler.NOTICE_MEMBER_ID);
            return "redirect:/member/login";
        }
        model.addAttribute("member", member);
        return "member/suspended";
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
        model.addAttribute("headerMember", member);
        // 폼이나 URL의 회원 ID 대신 Security로 확인한 로그인 회원 ID를 사용합니다.
        List<MemberReviewDto> myReviews = service.findMyReviews(id);
        model.addAttribute("myReviews", myReviews);

        // 내가 빌린 물품 간략하게 조회
        model.addAttribute("borrowerRequest",rentalSelectService.getAllRequestList(member.getUsername()));
        model.addAttribute("borrowerRentals",rentalSelectService.getAllRentalList(member.getUsername()));
        // 나에게 들어온 대여신청 간략하게 조회
        model.addAttribute("lenderRequest",rentalSelectService.getAllLenderRequestList(member.getUsername()));
        model.addAttribute("lenderRentals",rentalSelectService.getAllLenderRentalList(member.getUsername()));
        return "member/me";
    }

    // 요청의 회원 번호 대신 로그인한 회원의 번호로 물품을 조회합니다.
    @GetMapping("/me/items")
    public String myItems(Principal principal, Model model) {
        if (principal == null) {
            return "redirect:/member/login";
        }
        MemberEntity member = service.findByUsername(principal.getName());
        model.addAttribute("headerMember", member);
        model.addAttribute("items", service.findMyItems(member.getId()));
        return "item/myItem";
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

    // 로그인 회원의 닉네임만 수정합니다. 이메일은 요청값으로 받지 않습니다.
    @PostMapping("/me/edit")
    public String edit(@RequestParam String name,
                       Principal principal, RedirectAttributes flash) {
        Long id = memberId(principal);
        if (id == null) {
            return "redirect:/member/login";
        }
        try {
            service.updateName(id, name);
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
            return "redirect:/member/me/edit";
        }
        flash.addFlashAttribute("message", "회원 정보를 수정했습니다.");
        return "redirect:/member/me";
    }

    // 이 세 값은 서버 세션에만 보관하며, HTML이나 URL로 전달하지 않습니다.
    private static final String PASSWORD_MEMBER_ID = "passwordVerifiedMemberId";
    private static final String PASSWORD_VERIFIED_AT = "passwordVerifiedAt";
    private static final String PASSWORD_VERIFIED_HASH = "passwordVerifiedHash";
    private static final long PASSWORD_VERIFY_MILLIS = 5 * 60 * 1000L;

    @GetMapping("/me/password/verify")
    public String passwordVerifyForm(HttpSession session) {
        clearPasswordVerification(session);
        return "member/password-verify";
    }

    @PostMapping("/me/password/verify")
    public String verifyPassword(@RequestParam(defaultValue = "") String currentPassword,
                                 Principal principal, HttpSession session, RedirectAttributes flash) {
        clearPasswordVerification(session);
        Long id = memberId(principal);
        if (id == null) return "redirect:/member/login";
        try {
            String verifiedHash = service.verifyCurrentPassword(id, currentPassword);
            session.setAttribute(PASSWORD_MEMBER_ID, id);
            session.setAttribute(PASSWORD_VERIFIED_AT, System.currentTimeMillis());
            session.setAttribute(PASSWORD_VERIFIED_HASH, verifiedHash);
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
            return "redirect:/member/me/password/verify";
        }
        return "redirect:/member/me/password";
    }

    @GetMapping("/me/password")
    public String passwordForm(Principal principal, HttpSession session, RedirectAttributes flash) {
        Long id = memberId(principal);
        if (id == null) return "redirect:/member/login";
        if (!hasPasswordVerification(session, id)) {
            Object verifiedAt = session.getAttribute(PASSWORD_VERIFIED_AT);
            if (verifiedAt instanceof Long
                    && System.currentTimeMillis() - (Long) verifiedAt >= PASSWORD_VERIFY_MILLIS) {
                flash.addFlashAttribute("error", "확인 시간이 만료되었습니다. 현재 비밀번호를 다시 입력해 주세요.");
            } else {
                flash.addFlashAttribute("error", "현재 비밀번호를 먼저 확인해 주세요.");
            }
            clearPasswordVerification(session);
            return "redirect:/member/me/password/verify";
        }
        return "member/password";
    }

    @PostMapping("/me/password")
    public String changePassword(@RequestParam(defaultValue = "") String newPassword,
                                 @RequestParam(defaultValue = "") String passwordConfirm,
                                 Principal principal, HttpServletRequest request, HttpServletResponse response,
                                 HttpSession session, RedirectAttributes flash) {
        Long id = memberId(principal);
        if (id == null) return "redirect:/member/login";
        if (!hasPasswordVerification(session, id)) {
            Object verifiedAt = session.getAttribute(PASSWORD_VERIFIED_AT);
            if (verifiedAt instanceof Long
                    && System.currentTimeMillis() - (Long) verifiedAt >= PASSWORD_VERIFY_MILLIS) {
                flash.addFlashAttribute("error", "확인 시간이 만료되었습니다. 현재 비밀번호를 다시 입력해 주세요.");
            } else {
                flash.addFlashAttribute("error", "현재 비밀번호를 먼저 확인해 주세요.");
            }
            clearPasswordVerification(session);
            return "redirect:/member/me/password/verify";
        }
        try {
            service.changePassword(id, (String) session.getAttribute(PASSWORD_VERIFIED_HASH), newPassword, passwordConfirm);
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
            return "redirect:/member/me/password";
        }
        clearPasswordVerification(session);
        new SecurityContextLogoutHandler().logout(request, response, null);
        flash.addFlashAttribute("message", "비밀번호를 변경했습니다. 새 비밀번호로 로그인해 주세요.");
        return "redirect:/member/login";
    }

    private boolean hasPasswordVerification(HttpSession session, Long id) {
        Object verifiedId = session.getAttribute(PASSWORD_MEMBER_ID);
        Object verifiedAt = session.getAttribute(PASSWORD_VERIFIED_AT);
        Object verifiedHash = session.getAttribute(PASSWORD_VERIFIED_HASH);
        if (!id.equals(verifiedId) || !(verifiedAt instanceof Long) || !(verifiedHash instanceof String)) {
            return false;
        }
        long elapsed = System.currentTimeMillis() - (Long) verifiedAt;
        return elapsed >= 0 && elapsed < PASSWORD_VERIFY_MILLIS
                && service.find(id).getPasswordHash().equals(verifiedHash);
    }

    private void clearPasswordVerification(HttpSession session) {
        session.removeAttribute(PASSWORD_MEMBER_ID);
        session.removeAttribute(PASSWORD_VERIFIED_AT);
        session.removeAttribute(PASSWORD_VERIFIED_HASH);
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
