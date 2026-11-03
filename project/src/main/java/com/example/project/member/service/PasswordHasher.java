package com.example.project.member.service;

import org.springframework.stereotype.Component;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

@Component
public class PasswordHasher {
    private static final int ITERATIONS = 600_000;
    // PBKDF2: 비밀번호 원문을 저장하지 않고 검증용 값을 계산하는 표준 방식입니다.
    public String hash(String password) {
        byte[] salt = new byte[16];
        // salt는 같은 비밀번호도 다른 저장값이 나오도록 하는 무작위 값입니다.
        SecureRandom random = new SecureRandom();
        random.nextBytes(salt);
        byte[] passwordHash = derive(password, salt, ITERATIONS);
        String saltText = Base64.getEncoder().encodeToString(salt);
        String hashText = Base64.getEncoder().encodeToString(passwordHash);

        // 로그인할 때 같은 조건으로 계산할 수 있도록 세 값을 함께 저장합니다.
        return ITERATIONS + ":" + saltText + ":" + hashText;
    }
    public boolean matches(String password, String encoded) {
        String[] parts = encoded.split(":");
        int iterations = Integer.parseInt(parts[0]);
        byte[] salt = Base64.getDecoder().decode(parts[1]);
        byte[] savedHash = Base64.getDecoder().decode(parts[2]);
        byte[] inputHash = derive(password, salt, iterations);

        // 단순 문자열 비교로 바꾸지 않고 보안용 비교 메서드를 유지합니다.
        return MessageDigest.isEqual(savedHash, inputHash);
    }
    private byte[] derive(String password, byte[] salt, int iterations) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, 256);
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] passwordHash = factory.generateSecret(spec).getEncoded();
            return passwordHash;
        } catch (java.security.GeneralSecurityException e) {
            throw new IllegalStateException(e);
        } finally {
            // 계산이 끝나면 명세 객체 안의 비밀번호 값을 지웁니다.
            spec.clearPassword();
        }
    }
}
