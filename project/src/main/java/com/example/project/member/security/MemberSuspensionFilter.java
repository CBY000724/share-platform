package com.example.project.member.security;

import com.example.project.member.entity.MemberEntity;
import com.example.project.member.repository.MemberRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.filter.OncePerRequestFilter;

@RequiredArgsConstructor
public class MemberSuspensionFilter extends OncePerRequestFilter {
    private final MemberRepository repository;
    private final MemberLoginSuccessHandler loginHandler;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        // 기존 Security 적용 범위 밖의 팀원 주소에서도 로그인 세션의 정지를 확인합니다.
        if ((authentication == null || authentication instanceof AnonymousAuthenticationToken)
                && request.getSession(false) != null) {
            Object saved = request.getSession(false).getAttribute(
                    HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY);
            if (saved instanceof SecurityContext) {
                authentication = ((SecurityContext) saved).getAuthentication();
            }
        }
        if (authentication != null && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {
            MemberEntity member = repository.findByUsername(authentication.getName()).orElse(null);
            if (member == null) {
                new SecurityContextLogoutHandler().logout(request, response, authentication);
                response.sendRedirect(request.getContextPath() + "/member/login");
                return;
            }
            // 비밀번호가 변경되면 다른 기기에 남은 이전 로그인도 다음 요청에서 종료합니다.
            Object loginHash = request.getSession(false) == null ? null
                    : request.getSession(false).getAttribute(MemberLoginSuccessHandler.LOGIN_PASSWORD_HASH);
            if (!member.getPasswordHash().equals(loginHash)) {
                new SecurityContextLogoutHandler().logout(request, response, authentication);
                response.sendRedirect(request.getContextPath() + "/member/login");
                return;
            }
            if (member.isSuspended()) {
                loginHandler.showSuspension(request, response, authentication, member);
                return;
            }
        }
        chain.doFilter(request, response);
    }
}
