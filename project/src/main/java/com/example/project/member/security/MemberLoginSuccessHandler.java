package com.example.project.member.security;

import com.example.project.member.entity.MemberEntity;
import com.example.project.member.repository.MemberRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MemberLoginSuccessHandler implements AuthenticationSuccessHandler {
    public static final String LOGIN_PASSWORD_HASH = "loginPasswordHash";
    public static final String NOTICE_MEMBER_ID = "suspensionNoticeMemberId";
    private final MemberRepository repository;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        // 이 시점은 Security가 아이디와 비밀번호 검증을 완료한 뒤입니다.
        MemberEntity member = repository.findByUsername(authentication.getName()).orElse(null);
        if (member != null && member.isSuspended()) {
            showSuspension(request, response, authentication, member);
            return;
        }
        if (member == null) {
            new SecurityContextLogoutHandler().logout(request, response, authentication);
            response.sendRedirect(request.getContextPath() + "/member/login?error");
            return;
        }
        request.getSession().setAttribute(LOGIN_PASSWORD_HASH, member.getPasswordHash());
        request.getSession().removeAttribute(NOTICE_MEMBER_ID);
        response.sendRedirect(request.getContextPath() + "/member/me");
    }

    public void showSuspension(HttpServletRequest request, HttpServletResponse response,
                               Authentication authentication, MemberEntity member) throws IOException {
        // 로그인 권한과 기존 세션을 없앤 뒤, 안내에 필요한 회원 번호만 새 세션에 저장합니다.
        new SecurityContextLogoutHandler().logout(request, response, authentication);
        request.getSession(true).setAttribute(NOTICE_MEMBER_ID, member.getId());
        response.sendRedirect(request.getContextPath() + "/member/suspended");
    }
}
