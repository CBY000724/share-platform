package com.example.project.review.entity;

import jakarta.persistence.*;

import lombok.Getter;
import com.example.project.item.entity.ItemEntity;
import com.example.project.member.entity.MemberEntity;
import com.example.project.rental.entity.RentalEntity;
import org.hibernate.annotations.Check;

@Entity
@Table(name = "review")
// DB에서 후기를 저장하거나 수정할 때 평점이 1~5점인지 검사합니다.
@Check(name = "ck_review_rating", constraints = "rating BETWEEN 1 AND 5")
@Getter // 가져오기 조회
public class ReviewEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 후기 작성 시 회원과 물품은 연결된 대여 내역에서 가져와 저장합니다.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private MemberEntity member;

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

    public ReviewEntity(RentalEntity rental, String content, int rating) {
        this.member = rental.getMember();
        this.item = rental.getItem();
        this.rental = rental;
        this.content = content;
        this.rating = rating;
    }

    public MemberEntity getMember() {
        return rental.getMember();
    }

    public ItemEntity getItem() {
        return rental.getItem();
    }

    // 필드 변경 메서드
    public void updateContentAndRating(String content, int rating) {
        this.content = content;
        this.rating = rating;
    }

}

