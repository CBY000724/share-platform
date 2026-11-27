package com.example.project.rental.entity;


import com.example.project.item.entity.ItemEntity;
import com.example.project.member.entity.MemberEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor
@AllArgsConstructor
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

    // (신청 관련)
    // 대여 신청일 (신청서 최초 저장 시 신청일 자동 생성)
    @Column(nullable = false)
    private LocalDateTime requestedAt;
    @PrePersist // insert 전 자동입력
    protected void onCreate() {
        requestedAt = LocalDateTime.now();
    }

    // 신청 내용 수정일(승인 전 가능)
    @Column
    private LocalDateTime updatedAt;

    // 대여 신청 내용
    @Column(length = 500)
    private String requestContent;

    // (대여기간 관련)
    // 대여 시작 희망일(대여 시작일자)
    @Column(nullable = false)
    private LocalDateTime rentalStartDate;

    // 대여 종료 예정일(대여 종료일자)
    @Column(nullable = false)
    private LocalDateTime rentalEndDate;

    // 소유자 대여 승인일
    @Column
    private LocalDateTime approvedAt;
    // 승인 서비스는 updateRentalStatus("승인") 대신 이 메서드를 호출해 상태와 승인 시각을 함께 기록합니다.
    public void approve(){
        this.rentalStatus="승인";
        this.approvedAt=LocalDateTime.now();
    }

    // (반납 관련)
    // 실제 반납일
    @Column
    private LocalDateTime returnedAt;

    // 이전의 updateRentalStatus("반납") 호출은 상태만 바꿨습니다.
    // 실제 반납 시각도 함께 저장해 상세 화면과 소유자 목록에서 반납일을 표시할 수 있게 합니다.
    public void returnItem() {
        this.rentalStatus = "반납";
        this.returnedAt = LocalDateTime.now();
    }

    // 대여 상태
    @Column(nullable = false)
    private String rentalStatus;
    // 대여 상태 변경
    public void updateRentalStatus(String rentalStatus){
        this.rentalStatus = rentalStatus;
    };

    // 신청서 저장용 생성자
    public RentalEntity(
            MemberEntity member,
            ItemEntity item,
            LocalDateTime rentalStartDate,
            LocalDateTime rentalEndDate,
            String requestContent
    ) {
        this.member = member;
        this.item = item;
        this.rentalStartDate = rentalStartDate;
        this.rentalEndDate = rentalEndDate;
        this.requestContent = requestContent;
        this.rentalStatus = "대기";
    }

    // 신청서 수정용 메서드
    public void updateRequest(
            LocalDateTime rentalStartDate,
            LocalDateTime  rentalEndDate,
            String requestContent
    ){
        this.rentalStartDate=rentalStartDate;
        this.rentalEndDate=rentalEndDate;
        this.requestContent=requestContent;
        this.updatedAt=LocalDateTime.now();
    }
}
