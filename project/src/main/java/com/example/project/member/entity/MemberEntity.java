package com.example.project.member.entity;

import jakarta.persistence.*;
import lombok.Getter;
import java.time.LocalDateTime;

@Entity
@Getter
@Table(name = "member")
public class MemberEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 40)
    private String username;
    @Column(nullable = false, length = 256)
    private String passwordHash;
    @Column(nullable = false, length = 50)
    private String name;
    @Column(nullable = false, length = 254)
    private String email;
    // 가입할 때는 항상 일반 회원입니다. 관리자 지정은 DB에서 별도로 합니다.
    @Column(name = "member_role", length = 20)
    private String role = "MEMBER";

    // 역할 컬럼이 없던 시절의 회원도 일반 회원으로 처리합니다.
    public String getRole() {
        if ("ADMIN".equals(role)) {
            return "ADMIN";
        }
        return "MEMBER";
    }

    // 기존 회원의 실제 가입일은 알 수 없으므로 null을 허용합니다.
    @Column(updatable = false)
    private LocalDateTime joinedAt;
    // 이미지 파일 내용을 바이트 배열로 DB에 저장합니다.
    @Lob
    private byte[] profileImage;

    // null 종료 시각은 기간 정지가 없다는 뜻입니다. 기존 회원도 그대로 사용할 수 있습니다.
    private LocalDateTime suspendedUntil;
    @Column(nullable = false, columnDefinition = "boolean default false")
    private boolean permanentlySuspended;
    @Column(length = 500)
    private String suspensionReason;
    private LocalDateTime suspendedAt;
    private String suspendedBy;

    public boolean isSuspended() {
        return permanentlySuspended
                || (suspendedUntil != null && LocalDateTime.now().isBefore(suspendedUntil));
    }

    public void suspend(String reason, int days, String adminUsername) {
        suspensionReason = reason;
        suspendedAt = LocalDateTime.now();
        suspendedBy = adminUsername;
        permanentlySuspended = days == 0;
        suspendedUntil = days == 0 ? null : suspendedAt.plusDays(days);
    }

    public void releaseSuspension() {
        permanentlySuspended = false;
        suspendedUntil = null;
    }

    // 새 회원이 처음 저장되기 직전에 가입일을 기록합니다.
    @PrePersist
    protected void recordJoinedAt() {
        if (joinedAt == null) {
            joinedAt = LocalDateTime.now();
        }
    }
    public boolean hasProfileImage() {
        return profileImage != null;
    }
    public void changeProfileImage(byte[] image) {
        this.profileImage = image;
    }
    // JPA가 DB의 회원 데이터를 객체로 만들 때 사용하는 기본 생성자입니다.
    protected MemberEntity() {
    }
    public MemberEntity(String username, String passwordHash, String name, String email) {
        this.username = username;
        this.passwordHash = passwordHash;
        update(name, email);
    }
    public void changeName(String name) {
        this.name = name;
    }

    public void changePassword(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public void update(String name, String email) {
        this.name = name;
        this.email = email;
    }
}
