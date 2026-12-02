package com.example.project.member.dto;

import lombok.Getter;
import lombok.Setter;

// 1. 회원가입 폼의 name과 같은 이름으로 입력값 8개를 묶습니다.
// 검사·비밀번호 해시 처리·Entity 생성은 기존처럼 Service에서 담당합니다.
@Getter
@Setter
public class MemberSignupDto {
    private String username = "";
    private String password = "";
    private String passwordConfirm = "";
    private String name = "";
    private String email = "";
    private String postcode = "";
    private String roadAddress = "";
    private String detailAddress = "";
}
