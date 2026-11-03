
package com.example.project.member.service;

import com.example.project.member.entity.MemberEntity;
import com.example.project.member.repository.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class MemberService {

    private final MemberRepository repository;
    private final PasswordHasher passwords;

    public MemberService(MemberRepository repository, PasswordHasher passwords) {
        this.repository = repository;
        this.passwords = passwords;
    }

    // 회원가입
    public void signup(String username, String password, String name, String email) {
        if (username == null || !username.matches("[A-Za-z0-9_]{4,40}")) {
            throw new IllegalArgumentException("아이디는 영문, 숫자, 밑줄로 4~40자 입력하세요.");
        }

        if (password == null || password.length() < 8 || password.length() > 128) {
            throw new IllegalArgumentException("비밀번호는 8~128자 입력하세요.");
        }

        validateProfile(name, email);

        if (repository.existsByUsername(username)) {
            throw new IllegalArgumentException("이미 사용 중인 아이디입니다.");
        }

        repository.saveAndFlush(
                new MemberEntity(username, passwords.hash(password), name.trim(), email.trim())
        );
    }

    // 로그인
    @Transactional(readOnly = true)
    public MemberEntity login(String username, String password) {
        MemberEntity member = repository.findByUsername(username).orElse(null);

        if (member == null || password == null || password.length() > 128
                || !passwords.matches(password, member.getPasswordHash())) {
            throw new IllegalArgumentException("아이디 또는 비밀번호를 확인하세요.");
        }

        return member;
    }

    // 회원 조회
    @Transactional(readOnly = true)
    public MemberEntity find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("회원을 찾을 수 없습니다."));
    }

    // 회원 정보 수정
    public void update(Long id, String name, String email) {
        validateProfile(name, email);
        find(id).update(name.trim(), email.trim());
    }

    // 프로필 이미지 변경 또는 삭제
    public void changeProfileImage(Long id, byte[] image) {
        find(id).changeProfileImage(image);
    }

    // 프로필 이미지 조회
    @Transactional(readOnly = true)
    public byte[] profileImage(Long id) {
        return find(id).getProfileImage();
    }

    // 회원 탈퇴
    public void delete(Long id, String password) {
        MemberEntity member = find(id);

        if (password == null || password.length() > 128
                || !passwords.matches(password, member.getPasswordHash())) {
            throw new IllegalArgumentException("비밀번호를 확인하세요.");
        }

        repository.delete(member);
    }

    // 이름 및 이메일 검증
    private void validateProfile(String name, String email) {
        if (name == null || name.isBlank() || name.trim().length() > 50) {
            throw new IllegalArgumentException("이름은 1~50자 입력하세요.");
        }

        if (email == null || email.length() > 254
                || !email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            throw new IllegalArgumentException("올바른 이메일을 입력하세요.");
        }
    }
}
