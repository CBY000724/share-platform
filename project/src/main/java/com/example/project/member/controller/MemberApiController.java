package com.example.project.member.controller;

import com.example.project.member.service.MemberService;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// 화면을 여는 Controller와 구분하여 JSON 데이터를 반환하는 API입니다.
@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class MemberApiController {
    private final MemberService memberService;

    @GetMapping("/username-availability")
    public ResponseEntity<Map<String, Object>> usernameAvailability(
            @RequestParam(defaultValue = "") String username) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean available = memberService.isUsernameAvailable(username);
            result.put("available", available);
            if (available) {
                result.put("message", "사용 가능한 아이디입니다.");
            } else {
                result.put("message", "이미 사용 중인 아이디입니다.");
            }
            return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(result);
        } catch (IllegalArgumentException e) {
            result.put("available", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().cacheControl(CacheControl.noStore()).body(result);
        }
    }
}
