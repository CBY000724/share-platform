package com.example.project.rental.entity;


import com.example.project.item.entity.ItemEntity;
import com.example.project.member.entity.MemberEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor
@Table(name="rental")
public class RentalEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "rental_id")
    // 대여 기록 PK
    private Long id;

    // 대여하는 회원
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private MemberEntity member;

    // 대여한 물품
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    private ItemEntity item;

    // 대여 신청일
    @Column(nullable = false)
    private LocalDateTime requestedAt;

    // 최초 저장(신청 완료) 시 신청일 자동 생성
    @PrePersist
    protected void onCreate() {
        requestedAt = LocalDateTime.now();
    }

    // 대여 승인일
    @Column
    private LocalDateTime approvedAt;

    // 반납 예정일
    @Column(nullable = false)
    private LocalDateTime returnDueDate;

    // 대여 상태
    @Column(nullable = false)
    private String rentalStatus;

}
