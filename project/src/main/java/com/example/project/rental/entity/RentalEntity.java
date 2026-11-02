package com.example.project.rental.entity;


import com.example.project.item.entity.ItemEntity;
import com.example.project.member.entity.MemberEntity;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name="rental")
public class RentalEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "rental_id")
    // 대여 PK
    private Long id;

    // 대여한 회원
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private MemberEntity member;

    // 대여한 물품
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    private ItemEntity item;

    // 대여 시작일
    @Column(nullable = false)
    private LocalDateTime rentalDate;

    // 반납 예정일
    @Column(nullable = false)
    private LocalDateTime dueDate;

    // 실제 반납일
    private LocalDateTime returnDate;

    // 대여 상태
    @Column(nullable = false)
    private String status;

    // 대여 기록 생성일
    @Column(nullable = false)
    private LocalDateTime createdAt;


}
