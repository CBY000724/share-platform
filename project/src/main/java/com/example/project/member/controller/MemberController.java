package com.example.project.member.controller;

import com.example.project.rental.service.*;
import com.example.project.item.service.CategoryService;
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
    private final CategoryService categoryService;
    private final com.example.project.favorite.service.FavoriteService favoriteService;

    // 1. 회원가입

    // 회원가입 폼을 보여 줍니다. 화면 이름은 templates/member/signup.html과 연결됩니다.
    @GetMapping("/signup")
    public String signupForm() {
        return "member/signup";
    }

    // 가입 입력값을 Service에 전달하고 성공·오류 메시지를 다음 화면에 한 번 표시합니다.
    @PostMapping("/signup")
    public String signup(@RequestParam String username, @RequestParam String password,
                         @RequestParam(defaultValue = "") String passwordConfirm,
                         @RequestParam String name, @RequestParam String email,
                         @RequestParam(defaultValue = "") String postcode,
                         @RequestParam(defaultValue = "") String roadAddress,
                         @RequestParam(defaultValue = "") String detailAddress,
                         RedirectAttributes flash) {
        try {
            // 누락된 주소도 Service에서 검사하여 가입 화면에 오류 메시지로 안내합니다.
            service.signup(username, password, passwordConfirm, name, email,
                    postcode, roadAddress, detailAddress);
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

    // 2. 로그인 화면

    // 로그인 화면만 보여 줍니다. POST /member/login과 POST /member/logout의 실제 인증 처리는 Spring Security가 담당합니다.
    @GetMapping("/login")
    public String loginForm() {
        return "member/login";
    }

    // 3. 마이페이지와 내 등록 물품 조회

    // 로그인 회원을 기준으로 회원 정보·후기·대여 요약 목록을 Model에 담아 마이페이지에 전달합니다.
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
        model.addAttribute("favoriteItems", favoriteService.getFavorites(member.getUsername(), null));

        // 내가 빌린 물품 간략하게 조회
        model.addAttribute("borrowerRequest",rentalSelectService.getAllRequestList(member.getUsername()));
        model.addAttribute("borrowerRentals",rentalSelectService.getAllRentalList(member.getUsername()));
        // 나에게 들어온 대여신청 간략하게 조회
        model.addAttribute("lenderRequest",rentalSelectService.getAllLenderRequestList(member.getUsername()));
        model.addAttribute("lenderRentals",rentalSelectService.getAllLenderRentalList(member.getUsername()));
        return "member/me";
    }

    // 요청으로 받은 임의 회원 번호 대신 로그인 회원 번호로 내 물품만 조회합니다.
    @GetMapping("/me/items")
    public String myItems(@RequestParam(required = false) Long categoryId,
                          Principal principal, Model model) {
        if (principal == null) {
            return "redirect:/member/login";
        }
        MemberEntity member = service.findByUsername(principal.getName());
        model.addAttribute("headerMember", member);
        model.addAttribute("items", service.findMyItems(member.getId(), categoryId));
        model.addAttribute("categories", categoryService.findAllCategories());
        model.addAttribute("selectedCategoryId", categoryId);
        return "item/myItem";
    }

    // 4. 닉네임 수정

    // 기존 회원 정보를 수정 폼에 표시합니다. 로그인 아이디와 이메일은 조회용입니다.
    @GetMapping("/me/edit")
    public String editForm(Principal principal, Model model) {
        // 로그인 아이디로 회원을 한 번만 조회합니다.
        MemberEntity member = service.findByUsername(principal.getName());
        model.addAttribute("member", member);
        return "member/edit";
    }

    // name만 받아 닉네임을 수정합니다. 이메일과 로그인 아이디는 변경 요청값으로 받지 않습니다.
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

    // 5. 현재 비밀번호 재확인과 비밀번호 변경

    // 재확인 기록의 세션 키와 유효 시간입니다. 값은 HTML이나 URL로 전달하지 않습니다.
    private static final String PASSWORD_MEMBER_ID = "passwordVerifiedMemberId";
    private static final String PASSWORD_VERIFIED_AT = "passwordVerifiedAt";
    private static final String PASSWORD_VERIFIED_HASH = "passwordVerifiedHash";
    private static final long PASSWORD_VERIFY_MILLIS = 5 * 60 * 1000L;

    // 기존 확인 기록을 지우고 현재 비밀번호 입력 화면을 보여 줍니다.
    @GetMapping("/me/password/verify")
    public String passwordVerifyForm(HttpSession session) {
        clearPasswordVerification(session);
        return "member/password-verify";
    }

    // 현재 비밀번호가 맞으면 본인 회원 번호·확인 시각·당시 해시를 서버 세션에 기록합니다.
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

    // 확인 기록이 유효할 때만 새 비밀번호 화면을 보여 줍니다. 만료되면 재확인 화면으로 보냅니다.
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

    // 변경 POST에서도 확인 기록을 재검사합니다. 저장에 성공하면 확인 기록과 기존 로그인을 종료합니다.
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

    // 본인 기록인지, 저장값 타입이 맞는지, 5분 이내인지, 확인 후 비밀번호가 바뀌지 않았는지 검사합니다.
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

    // 비밀번호 재확인에 사용한 세션 값 세 개만 삭제합니다. 이 메서드 자체가 로그아웃 처리는 아닙니다.
    private void clearPasswordVerification(HttpSession session) {
        session.removeAttribute(PASSWORD_MEMBER_ID);
        session.removeAttribute(PASSWORD_VERIFIED_AT);
        session.removeAttribute(PASSWORD_VERIFIED_HASH);
    }

    // 6. 프로필 이미지 업로드·조회·삭제

    // 파일을 Service에 전달해 검사·저장하고, 성공 또는 오류를 마이페이지에 안내합니다.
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

    // 로그인 회원의 이미지를 HTML이 아닌 PNG 바이트 응답으로 전달합니다. 이미지가 없으면 404를 반환합니다.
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

    // 저장된 이미지를 지워 기본 프로필이 표시되도록 하고 마이페이지로 돌아갑니다.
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

    // 업로드 크기 제한 예외를 잡아 마이페이지에 2MB 제한 안내를 표시합니다.
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String uploadTooLarge(RedirectAttributes flash) {
        flash.addFlashAttribute("error", "이미지는 2MB 이하로 선택해 주세요.");
        return "redirect:/member/me";
    }

    // 7. 회원 탈퇴

    // Service에서 비밀번호 확인·회원 삭제 후, Controller에서 로그인 정보와 세션을 종료합니다.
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

    // 8. 이용 정지 안내

    // 인증 처리기가 만든 안내용 세션의 회원 번호로 정지 안내를 조회합니다. 이 세션은 로그인 권한이 아닙니다.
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

    // 9. 여러 기능에서 함께 사용하는 본인 조회

    // Security가 확인한 Principal의 아이디로 회원 번호를 찾습니다. 비로그인이면 null을 반환합니다.
    private Long memberId(Principal principal) {
        if (principal == null) {
            return null;
        }
        // Principal은 Security가 확인한 로그인 사용자 정보입니다.
        MemberEntity member = service.findByUsername(principal.getName());
        return member.getId();
    }
}
