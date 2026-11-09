package com.example.project.review.entity;

import jakarta.persistence.*;

import lombok.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import com.example.project.item.entity.ItemEntity;
import com.example.project.member.entity.MemberEntity;
import com.example.project.rental.entity.RentalEntity;

@Entity
@Table(name = "review") // 테이블
@Getter // 가져오기 조회
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class ReviewEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_Id", nullable = false)
    private MemberEntity member; // Member 테이블 가져오기

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    private ItemEntity item;

    @ManyToOne(fetch = FetchType.LAZY)
    // 동시에 등록 요청이 들어와도 DB에서 대여 건당 리뷰 한 건을 보장합니다.
    @JoinColumn(name = "rental_id", nullable = false, unique = true)
    private RentalEntity rental;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(nullable = false)
    private int rating; // 1 ~ 5점

    // 필드 변경 메서드
    public void updateContentAndRating(String content, int rating) {
        this.content = content;
        this.rating = rating;
    }

}

