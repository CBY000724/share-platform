
package com.example.project.member.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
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

    // 회원 가입일
    // 기존 회원 데이터에는 가입일이 없으므로 null 허용
    @Column(updatable = false)
    private LocalDateTime joinedAt;

    // 프로필 이미지
    @Lob
    private byte[] profileImage;

    // 회원이 처음 저장될 때 가입일 자동 설정
    @PrePersist
    protected void recordJoinedAt() {
        if (joinedAt == null) {
            joinedAt = LocalDateTime.now();
        }
    }

    // JPA에서 사용하는 기본 생성자
    protected MemberEntity() {
    }

    // 회원 생성자
    public MemberEntity(String username, String passwordHash,
                        String name, String email) {
        this.username = username;
        this.passwordHash = passwordHash;
        update(name, email);
    }

    // 회원 정보 수정
    public void update(String name, String email) {
        this.name = name;
        this.email = email;
    }

    // Getter
    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    // 프로필 이미지 존재 여부
    public boolean hasProfileImage() {
        return profileImage != null;
    }

    // 프로필 이미지 조회
    public byte[] getProfileImage() {
        return profileImage;
    }

    // 프로필 이미지 변경
    public void changeProfileImage(byte[] image) {
        this.profileImage = image;
    }
}
