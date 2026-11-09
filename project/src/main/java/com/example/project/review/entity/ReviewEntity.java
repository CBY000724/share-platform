package com.example.project.review.entity;

import jakarta.persistence.*;

import lombok.Getter;
import com.example.project.item.entity.ItemEntity;
import com.example.project.member.entity.MemberEntity;
import com.example.project.rental.entity.RentalEntity;

@Entity
@Table(name = "review") // 테이블
@Getter // 가져오기 조회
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

    // JPA가 조회 결과를 엔티티로 만들 때 사용합니다.
    protected ReviewEntity() {
    }

    // 등록 시 물품은 대여 내역의 연관관계에서 가져옵니다.
    public ReviewEntity(MemberEntity member, RentalEntity rental, String content, int rating) {
        this.member = member;
        this.item = rental.getItem();
        this.rental = rental;
        this.content = content;
        this.rating = rating;
    }

    // 필드 변경 메서드
    public void updateContentAndRating(String content, int rating) {
        this.content = content;
        this.rating = rating;
    }

}

