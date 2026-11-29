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

    // 1. 회원가입과 아이디 중복 확인

    // 가입 입력값을 검사하고 비밀번호 해시를 만든 뒤 새 회원을 저장합니다.
    public void signup(String username, String password, String passwordConfirm, String name, String email,
                       String postcode, String roadAddress, String detailAddress) {
        validateUsername(username);
        validatePassword(password);
        // 확인용 비밀번호는 비교할 때만 사용하고 DB에는 저장하지 않습니다.
        if (!password.equals(passwordConfirm)) {
            throw new IllegalArgumentException("비밀번호가 일치하지 않습니다.");
        }
        validateProfile(name, email);
        validateAddress(postcode, roadAddress, detailAddress);
        boolean duplicateUsername = repository.existsByUsername(username);
        if (duplicateUsername) {
            throw new IllegalArgumentException("이미 사용 중인 아이디입니다.");
        }

        // 비밀번호 원문 대신 해시를 저장합니다.
        String passwordHash = passwords.encode(password);
        MemberEntity member = new MemberEntity(username, passwordHash, name.trim(), email.trim());
        // 검색으로 채운 주소도 요청값이므로 서버에서 검사한 후 공백을 정리해 저장합니다.
        member.changeAddress(postcode.trim(), roadAddress.trim(),
                detailAddress == null ? "" : detailAddress.trim());
        // 여기서 DB에 반영하여 중복 아이디 제약 오류를 Controller에서 처리하게 합니다.
        repository.saveAndFlush(member);
    }

    // 형식이 올바른 아이디가 DB에 없으면 true를 반환합니다.
    @Transactional(readOnly = true)
    public boolean isUsernameAvailable(String username) {
        validateUsername(username);
        return !repository.existsByUsername(username);
    }

    // 가입과 중복 확인에서 함께 사용하는 아이디 형식 검사입니다.
    private void validateUsername(String username) {
        if (username == null || !username.matches("[A-Za-z0-9_]{4,40}")) {
            throw new IllegalArgumentException("아이디는 영문, 숫자, 밑줄로 4~40자 입력하세요.");
        }
    }

    // 회원가입에 필요한 닉네임과 이메일을 검사합니다. 닉네임 검사는 validateName을 재사용합니다.
    private void validateProfile(String name, String email) {
        validateName(name);
        if (email == null || email.length() > 254 || !email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            throw new IllegalArgumentException("올바른 이메일을 입력하세요.");
        }
    }

    // 브라우저 required·readonly는 우회할 수 있으므로 서버에서도 주소를 필수로 검사합니다.
    // 이 검사는 형식·누락 검사이며, 실제 거주 여부를 인증하는 기능은 아닙니다.
    private void validateAddress(String postcode, String roadAddress, String detailAddress) {
        if (postcode == null || !postcode.trim().matches("[0-9]{5}")) {
            throw new IllegalArgumentException("주소 검색으로 5자리 우편번호를 입력해 주세요.");
        }
        if (roadAddress == null || roadAddress.isBlank() || roadAddress.trim().length() > 200) {
            throw new IllegalArgumentException("도로명주소를 1~200자로 입력해 주세요.");
        }
        if (detailAddress != null && detailAddress.trim().length() > 100) {
            throw new IllegalArgumentException("상세주소는 100자 이하로 입력해 주세요.");
        }
    }

    // 2. 회원 조회

    // 로그인 아이디(username)로 회원을 조회합니다. 결과가 없으면 예외로 알립니다.
    @Transactional(readOnly = true)
    public MemberEntity findByUsername(String username) {
        Optional<MemberEntity> result = repository.findByUsername(username);
        if (result.isEmpty()) {
            throw new IllegalArgumentException("회원을 찾을 수 없습니다.");
        }
        return result.get();
    }

    // 회원 번호(id)로 회원을 조회합니다. 수정·이미지·탈퇴 처리에서도 재사용합니다.
    @Transactional(readOnly = true)
    public MemberEntity find(Long id) {
        Optional<MemberEntity> result = repository.findById(id);
        if (result.isEmpty()) {
            throw new IllegalArgumentException("회원을 찾을 수 없습니다.");
        }
        return result.get();
    }

    // 3. 닉네임 수정

    // 닉네임만 수정합니다. 로그인 아이디와 이메일은 변경하지 않습니다.
    public void updateName(Long id, String name) {
        validateName(name);
        MemberEntity member = find(id);
        member.changeName(name.trim());
        repository.save(member);
    }

    // 가입과 닉네임 수정에서 함께 사용하는 검사입니다. 공백과 최대 길이를 확인합니다.
    private void validateName(String name) {
        if (name == null || name.isBlank() || name.trim().length() > 50) {
            throw new IllegalArgumentException("닉네임은 1~50자 입력하세요.");
        }
    }

    // 4. 현재 비밀번호 확인과 새 비밀번호 저장

    // 현재 비밀번호를 matches로 확인하고, 서버의 재확인 기록에 사용할 당시 해시를 반환합니다.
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

    // 확인 당시 해시가 여전히 같은지 검사한 뒤 새 비밀번호를 해시로 저장합니다.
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

    // 가입과 비밀번호 변경에서 함께 사용합니다. 허용 문자는 모두 1바이트이므로 길이만 검사합니다.
    private void validatePassword(String password) {
        if (password == null || password.length() < 8 || password.length() > 20) {
            throw new IllegalArgumentException("비밀번호는 8~20자로 입력해 주세요.");
        }
        // 전체 입력값이 영문·숫자·지정 특수문자로만 구성되어 있는지 검사합니다.
        if (!password.matches("[A-Za-z0-9!@#$%^&*]+")) {
            throw new IllegalArgumentException("비밀번호는 영문·숫자·특수문자 !@#$%^&*만 사용할 수 있습니다.");
        }
        // 지정 특수문자는 하나 이상 필수이며 대문자는 필수가 아닙니다.
        if (!password.matches(".*[!@#$%^&*].*")) {
            throw new IllegalArgumentException("비밀번호에 특수문자 !@#$%^&* 중 하나 이상을 포함해 주세요.");
        }
    }

    // 5. 프로필 이미지 저장·조회·삭제

    // 이미지 처리기가 검사·변환한 PNG 바이트를 회원 정보에 저장합니다.
    public void uploadProfileImage(Long id, MultipartFile image) {
        MemberEntity member = find(id);
        // 실제 이미지 검사와 크기 조절은 기존 전용 처리기에 맡깁니다.
        byte[] imageBytes = imageProcessor.process(image);
        member.changeProfileImage(imageBytes);
        repository.save(member);
    }

    // DB에 저장된 이미지 바이트를 반환합니다. Controller가 PNG 응답으로 전달합니다.
    @Transactional(readOnly = true)
    public byte[] profileImage(Long id) {
        MemberEntity member = find(id);
        return member.getProfileImage();
    }

    // 이미지 값을 null로 바꿔 기본 프로필이 표시되도록 합니다.
    public void deleteProfileImage(Long id) {
        MemberEntity member = find(id);
        member.changeProfileImage(null);
        repository.save(member);
    }

    // 6. 마이페이지의 내 활동 조회

    // Controller가 확인한 로그인 회원 번호로 등록 물품을 최신 번호순으로 조회합니다.
    @Transactional(readOnly = true)
    public List<ItemEntity> findMyItems(Long memberId, Long categoryId) {
        List<ItemEntity> items = itemRepository.findByMemberIdOrderByIdDesc(memberId);
        if (categoryId == null) {
            return items;
        }
        // 본인 물품 중 선택한 카테고리만 남깁니다. 다른 회원의 물품은 조회하지 않습니다.
        List<ItemEntity> result = new ArrayList<>();
        for (ItemEntity item : items) {
            if (item.getCategory() != null && categoryId.equals(item.getCategory().getId())) {
                result.add(item);
            }
        }
        return result;
    }

    // 로그인 회원의 후기를 조회하고 화면에 필요한 값만 MemberReviewDto 목록으로 옮깁니다.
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

    // 7. 회원 탈퇴

    // 현재 비밀번호가 맞는지 확인한 뒤 회원 삭제를 요청합니다. 인증 종료는 Controller에서 처리합니다.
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
}
