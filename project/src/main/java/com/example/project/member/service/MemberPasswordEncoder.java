package com.example.project.member.service;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.nio.charset.StandardCharsets;

// PasswordEncoder 인터페이스로 신규 BCrypt와 기존 비밀번호 검증을 연결합니다.
public class MemberPasswordEncoder implements PasswordEncoder {
    private final PasswordHasher legacyPasswords;
    private final BCryptPasswordEncoder bcrypt;

    public MemberPasswordEncoder(BCryptPasswordEncoder bcrypt, PasswordHasher legacyPasswords) {
        this.bcrypt = bcrypt;
        this.legacyPasswords = legacyPasswords;
    }

    @Override
    public String encode(CharSequence rawPassword) {
        return bcrypt.encode(rawPassword);
    }

    @Override
    public boolean matches(CharSequence rawPassword, String encodedPassword) {
        if (rawPassword == null || encodedPassword == null || rawPassword.length() > 128) {
            return false;
        }

        // 이전 프로젝트의 저장 형식: 600000:salt:hash
        if (encodedPassword.startsWith("600000:")) {
            return legacyPasswords.matches(rawPassword.toString(), encodedPassword);
        }

        // BCrypt는 최대 72바이트까지 처리합니다. 긴 비밀번호를 잘라서 비교하지 않습니다.
        int passwordBytes = rawPassword.toString().getBytes(StandardCharsets.UTF_8).length;
        if (passwordBytes > 72) {
            return false;
        }
        return bcrypt.matches(rawPassword, encodedPassword);
    }
}
