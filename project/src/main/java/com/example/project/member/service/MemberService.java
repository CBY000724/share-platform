package com.example.project.member.service;

import com.example.project.member.entity.MemberEntity;
import com.example.project.member.dto.MemberReviewDto;
import com.example.project.review.entity.ReviewEntity;
import com.example.project.review.repository.ReviewRepository;
import com.example.project.item.entity.ItemEntity;
import com.example.project.item.repository.ItemRepository;
import java.util.List;
import java.util.ArrayList;
import com.example.project.member.repository.MemberRepository;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.util.Optional;
import java.nio.charset.StandardCharsets;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
@RequiredArgsConstructor
// Service의 DB 변경 작업을 하나의 성공·실패 단위로 처리합니다.
@Transactional
public class MemberService {
    private final MemberRepository repository;
    private final PasswordEncoder passwords;
    private final ProfileImageProcessor imageProcessor;
    private final ReviewRepository reviewRepository;
    private final ItemRepository itemRepository;

    @Transactional(readOnly = true)
    public List<ItemEntity> findMyItems(Long memberId) {
        return itemRepository.findByMemberIdOrderByIdDesc(memberId);
    }

    @Transactional(readOnly = true)
    public List<MemberReviewDto> findMyReviews(Long memberId) {
        List<ReviewEntity> reviews = reviewRepository.findMyReviews(memberId);
        List<MemberReviewDto> result = new ArrayList<>();

        // 조회한 리뷰를 하나씩 읽어 화면에서 사용할 정보로 옮깁니다.
        for (ReviewEntity review : reviews) {
            Long itemId = review.getItem().getId();
            String itemTitle = review.getItem().getTitle();
            String content = review.getContent();
            int rating = review.getRating();
            MemberReviewDto dto = new MemberReviewDto(review.getId(), itemId, itemTitle, content, rating);
            result.add(dto);
        }
        return result;
    }

    public void signup(String username, String password, String passwordConfirm, String name, String email) {
        validateUsername(username);
        validatePassword(password);
        // 확인용 비밀번호는 비교할 때만 사용하고 DB에는 저장하지 않습니다.
        if (!password.equals(passwordConfirm)) {
            throw new IllegalArgumentException("비밀번호가 일치하지 않습니다.");
        }
        validateProfile(name, email);
        boolean duplicateUsername = repository.existsByUsername(username);
        if (duplicateUsername) {
            throw new IllegalArgumentException("이미 사용 중인 아이디입니다.");
        }

        // 비밀번호 원문 대신 해시를 저장합니다.
        String passwordHash = passwords.encode(password);
        MemberEntity member = new MemberEntity(username, passwordHash, name.trim(), email.trim());
        // 여기서 DB에 반영하여 중복 아이디 제약 오류를 Controller에서 처리하게 합니다.
        repository.saveAndFlush(member);
    }
    @Transactional(readOnly = true)
    public boolean isUsernameAvailable(String username) {
        validateUsername(username);
        return !repository.existsByUsername(username);
    }

    private void validateUsername(String username) {
        if (username == null || !username.matches("[A-Za-z0-9_]{4,40}")) {
            throw new IllegalArgumentException("아이디는 영문, 숫자, 밑줄로 4~40자 입력하세요.");
        }
    }

    @Transactional(readOnly = true)
    public MemberEntity findByUsername(String username) {
        Optional<MemberEntity> result = repository.findByUsername(username);
        if (result.isEmpty()) {
            throw new IllegalArgumentException("회원을 찾을 수 없습니다.");
        }
        return result.get();
    }

    @Transactional(readOnly = true)
    public MemberEntity find(Long id) {
        Optional<MemberEntity> result = repository.findById(id);
        if (result.isEmpty()) {
            throw new IllegalArgumentException("회원을 찾을 수 없습니다.");
        }
        return result.get();
    }
    public void updateName(Long id, String name) {
        validateName(name);
        MemberEntity member = find(id);
        member.changeName(name.trim());
        repository.save(member);
    }

    @Transactional(readOnly = true)
    public String verifyCurrentPassword(Long id, String currentPassword) {
        MemberEntity member = find(id);
        if (currentPassword == null || currentPassword.length() > 128
                || currentPassword.getBytes(StandardCharsets.UTF_8).length > 72
                || !passwords.matches(currentPassword, member.getPasswordHash())) {
            throw new IllegalArgumentException("현재 비밀번호가 일치하지 않습니다.");
        }
        // 확인 당시의 해시를 반환합니다. 이후 비밀번호가 바뀌면 확인 기록도 무효가 됩니다.
        return member.getPasswordHash();
    }

    public void changePassword(Long id, String verifiedHash, String newPassword, String passwordConfirm) {
        MemberEntity member = find(id);
        if (!member.getPasswordHash().equals(verifiedHash)) {
            throw new IllegalArgumentException("비밀번호가 변경되었습니다. 현재 비밀번호를 다시 확인하세요.");
        }
        validatePassword(newPassword);
        if (!newPassword.equals(passwordConfirm)) {
            throw new IllegalArgumentException("새 비밀번호가 일치하지 않습니다.");
        }
        member.changePassword(passwords.encode(newPassword));
        repository.saveAndFlush(member);
    }

    private void validatePassword(String password) {
        if (password == null || password.length() < 8 || password.length() > 128) {
            throw new IllegalArgumentException("비밀번호는 8~128자 입력하세요.");
        }
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("비밀번호는 영문·숫자 기준 최대 72자, 한글은 더 짧게 입력해 주세요.");
        }
    }
    public void uploadProfileImage(Long id, MultipartFile image) {
        MemberEntity member = find(id);
        // 실제 이미지 검사와 크기 조절은 기존 전용 처리기에 맡깁니다.
        byte[] imageBytes = imageProcessor.process(image);
        member.changeProfileImage(imageBytes);
        repository.save(member);
    }

    public void deleteProfileImage(Long id) {
        MemberEntity member = find(id);
        member.changeProfileImage(null);
        repository.save(member);
    }
    @Transactional(readOnly = true)
    public byte[] profileImage(Long id) {
        MemberEntity member = find(id);
        return member.getProfileImage();
    }
    public void delete(Long id, String password) {
        MemberEntity member = find(id);
        if (password == null || password.length() > 128) {
            throw new IllegalArgumentException("비밀번호를 확인하세요.");
        }
        boolean correctPassword = passwords.matches(password, member.getPasswordHash());
        if (!correctPassword) {
            throw new IllegalArgumentException("비밀번호를 확인하세요.");
        }
        repository.delete(member);
    }
    private void validateName(String name) {
        if (name == null || name.isBlank() || name.trim().length() > 50) {
            throw new IllegalArgumentException("닉네임은 1~50자 입력하세요.");
        }
    }

    private void validateProfile(String name, String email) {
        validateName(name);
        if (email == null || email.length() > 254 || !email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            throw new IllegalArgumentException("올바른 이메일을 입력하세요.");
        }
    }
}
