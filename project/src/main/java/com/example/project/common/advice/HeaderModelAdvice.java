package com.example.project.common.advice;

import com.example.project.member.entity.MemberEntity;
import com.example.project.member.service.MemberService;
import java.security.Principal;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

// 각 Controller에서 같은 코드를 반복하지 않고 공통 헤더에 회원 정보를 전달합니다.
@ControllerAdvice
@RequiredArgsConstructor
public class HeaderModelAdvice {
    private final MemberService memberService;

    @ModelAttribute("headerMember")
    public MemberEntity headerMember(Principal principal) {
        if (principal == null) {
            return null;
        }
        return memberService.findByUsername(principal.getName());
    }
}
