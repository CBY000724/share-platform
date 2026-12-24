package com.example.project.member.entity;

import jakarta.persistence.*;
import lombok.Getter;
import java.time.LocalDateTime;

@Entity
@Getter
@Table(name = "member")
public class MemberEntity {

    // 1. 회원 기본 정보

    // 회원 번호(PK)이며 DB에서 자동 생성합니다.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 로그인 아이디입니다. DB에서 중복을 허용하지 않습니다.
    @Column(nullable = false, unique = true, length = 40)
    private String username;

    // 비밀번호 원문 대신 BCrypt 해시를 저장합니다.
    @Column(nullable = false, length = 256)
    private String passwordHash;

    // 사이트에서 표시하는 이름·닉네임입니다.
    @Column(nullable = false, length = 50)
    private String name;

    // 회원 이메일입니다. 현재 닉네임 수정 기능에서는 변경하지 않습니다.
    @Column(nullable = false, length = 254)
    private String email;

    // 가입 주소: 기존 회원·예시 데이터에는 주소가 없을 수 있어 DB는 null을 허용합니다.
    // 새 회원의 필수 입력 검사는 MemberService에서 수행합니다.
    @Column(length = 5)
    private String postcode;

    @Column(length = 200)
    private String roadAddress;

    // 동·호수 등 상세주소가 없는 주택도 있어 선택 입력으로 저장합니다.
    @Column(length = 100)
    private String detailAddress;

    // 2. 권한과 가입일

    // 가입 시 일반 회원입니다. 관리자 지정은 별도로 합니다.
    @Column(name = "member_role", length = 20)
    private String role = "MEMBER";

    // 가입일은 수정 대상에서 제외합니다. 기존 가입일을 알 수 없으면 null일 수 있습니다.
    @Column(updatable = false)
    private LocalDateTime joinedAt;

    // 3. 프로필 이미지

    // 파일 경로가 아닌 이미지 내용(byte 배열)을 DB에 저장합니다.
    @Lob
    private byte[] profileImage;

    // 4. 이용 정지 정보

    // 기간 정지 종료 시각입니다. null이어도 영구 정지 여부는 따로 확인해야 합니다.
    private LocalDateTime suspendedUntil;

    // true이면 종료 시각과 관계없이 영구 정지 상태입니다.
    @Column(nullable = false, columnDefinition = "boolean default false")
    private boolean permanentlySuspended;

    // 최근 정지 사유입니다.
    @Column(length = 500)
    private String suspensionReason;

    // 최근 정지를 적용한 시각입니다.
    private LocalDateTime suspendedAt;

    // 최근 정지를 적용한 관리자 아이디입니다.
    private String suspendedBy;

    // 5. 객체 생성

    // JPA가 DB 데이터를 회원 객체로 만들 때 사용하는 기본 생성자입니다.
    protected MemberEntity() {
    }

    // 회원가입에서 검증·해시 처리를 마친 값으로 회원 객체를 만듭니다.
    public MemberEntity(String username, String passwordHash, String name, String email) {
        this.username = username;
        this.passwordHash = passwordHash;
        update(name, email);
    }

    // 회원가입에서 검증한 주소를 설정합니다. 외부 주소 API가 DB를 직접 저장하는 것은 아닙니다.
    public void changeAddress(String postcode, String roadAddress, String detailAddress) {
        this.postcode = postcode;
        this.roadAddress = roadAddress;
        this.detailAddress = detailAddress;
    }

    // 6. 회원 기본 정보 변경

    // 생성자 등에서 이름과 이메일을 함께 설정합니다. 닉네임 수정은 changeName을 사용합니다.
    public void update(String name, String email) {
        this.name = name;
        this.email = email;
    }

    // 닉네임만 바꿉니다. 입력값 검증은 MemberService에서 먼저 수행합니다.
    public void changeName(String name) {
        this.name = name;
    }

    // Service가 만든 비밀번호 해시로 바꿉니다. 원문을 전달하는 메서드가 아닙니다.
    public void changePassword(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    // 7. 권한 조회와 가입일 기록

    // ADMIN인 경우만 관리자이며, null을 포함한 나머지 값은 MEMBER로 처리합니다.
    public String getRole() {
        if ("ADMIN".equals(role)) {
            return "ADMIN";
        }
        return "MEMBER";
    }

    // 최초 저장 직전 JPA가 호출합니다. 가입일이 비어 있을 때만 기록합니다.
    @PrePersist
    protected void recordJoinedAt() {
        if (joinedAt == null) {
            joinedAt = LocalDateTime.now();
        }
    }

    // 8. 프로필 이미지 확인과 변경

    // 사진과 기본 프로필 중 무엇을 표시할지 판단할 때 사용합니다.
    public boolean hasProfileImage() {
        return profileImage != null;
    }

    // 검사·변환된 이미지 바이트를 설정합니다. null이면 기본 프로필로 돌아갑니다.
    public void changeProfileImage(byte[] image) {
        this.profileImage = image;
    }

    // 9. 이용 정지 판정·적용·해제

    // 영구 정지이거나 현재 시각이 정지 종료 전이면 true입니다.
    public boolean isSuspended() {
        return permanentlySuspended
                || (suspendedUntil != null && LocalDateTime.now().isBefore(suspendedUntil));
    }

    // days=0은 영구 정지입니다. 기간·사유·관리자 권한 검증은 호출하는 Service가 담당합니다.
    public void suspend(String reason, int days, String adminUsername) {
        suspensionReason = reason;
        suspendedAt = LocalDateTime.now();
        suspendedBy = adminUsername;
        permanentlySuspended = days == 0;
        suspendedUntil = days == 0 ? null : suspendedAt.plusDays(days);
    }

    // 이용 제한만 해제합니다. 최근 사유·처리 시각·처리자는 남겨 둡니다.
    public void releaseSuspension() {
        permanentlySuspended = false;
        suspendedUntil = null;
    }
}
