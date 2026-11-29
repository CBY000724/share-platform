package com.example.project.rental.entity;

import com.example.project.member.entity.MemberEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "rental_chat_message")
public class RentalChatMessageEntity {

    // 메세지 최대 글자 수
    public static final int MAX_CONTENT_LENGTH = 1000;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "rental_caht_id")
    private Long id;

    // 대여 1건에 채팅 메세지 여러개 연결
    /*  LAZY: 실제로 getRental()을 쓸 때만 DB 조회
        optional = false: 대여 정보는 반드시 필요 */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "rental_id", nullable = false)
    private RentalEntity rental;

    // 회원 1명이 메세지 여러개 연결 (소유자 또는 대여자)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sender_id", nullable = false)
    private MemberEntity sender;

    @Column(nullable = false, length = MAX_CONTENT_LENGTH)
    private String content;

    // 메시지 전송 시각 컬럼 (DB 컬럼명 created_at, null 금지, 저장 후 수정 불가)
    @Column(name = "message_created_at", nullable = false, updatable = false)
    private LocalDateTime messageCreatedAt;
    // DB에 INSERT(저장)되기 바로 직전에 JPA가 자동으로 실행
    @PrePersist
    protected void onMessageCreate() {
        // 전송 시각이 비어 있으면 현재 시각을 자동으로 채움
        if (this.messageCreatedAt == null) {
            this.messageCreatedAt = LocalDateTime.now();
        }
    }

    // 새 메시지를 만들 때 필요한 3가지 값(대여, 보낸 사람, 내용)을 받아 객체 생성
    // DTO > Entity
    public RentalChatMessageEntity(RentalEntity rental, MemberEntity sender, String content) {
        this.rental = rental;
        this.sender = sender;
        this.content = content;
    }


}
