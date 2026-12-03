package com.example.project.item.entity;
import com.example.project.member.entity.MemberEntity;
import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "ITEM")
@Getter
@NoArgsConstructor
public class ItemEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "item_id")
    private Long id;

    @Column(nullable = false)
    private String title;       // 아이템 제목

    private String description; // 아이템 설명

    private Integer price;      // 가격

    @Column(name = "image_url")
    private String imageUrl;

    // 소유자가 빌려줄 수 있는 날짜 범위. 기존 물품은 두 값이 null이면 기간 제한이 없습니다.
    private LocalDate availableFrom;
    private LocalDate availableUntil;

    public void updateAvailability(LocalDate from, LocalDate until) {
        this.availableFrom = from;
        this.availableUntil = until;
    }

    // 대여 신청·수정·승인에서 같은 기준으로 검사합니다. 경계 날짜도 대여 가능합니다.
    public void validateAvailability(LocalDate start, LocalDate end) {
        if (start == null || end == null) {
            throw new IllegalArgumentException("대여 시작일과 종료일을 입력해 주세요.");
        }
        if ((availableFrom != null && start.isBefore(availableFrom))
                || (availableUntil != null && end.isAfter(availableUntil))) {
            throw new IllegalArgumentException("물품의 대여 가능 기간 안에서 신청해 주세요.");
        }
    }

    //여러 아이템 하나의 카테고리
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id") // 외래키(FK) 연결
    private CategoryEntity category;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id") // 외래키(FK) 연결
    private MemberEntity member;

    // 아이템 생성
    public ItemEntity(String title, String description, Integer price, CategoryEntity category, MemberEntity member) {
        this.title = title;
        this.description = description;
        this.price = price;
        this.category = category;
        this.member = member;
    }

    //    아이템 업데이트
    public void update(String title, String description, Integer price) {
        this.title = title;
        this.description = description;
        this.price = price;
    }

    public String getImageUrl() {
        return this.imageUrl;
    }
    // 아이템 사진 경로 저장
    public void updateImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}
