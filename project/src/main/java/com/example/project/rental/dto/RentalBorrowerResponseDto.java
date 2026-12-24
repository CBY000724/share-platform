package com.example.project.rental.dto;

import com.example.project.payment.entity.RentalPayment;
import com.example.project.rental.entity.RentalEntity;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class RentalBorrowerResponseDto {
    // (내가 다른 사람에게 신청한 대여 목록/물건을 대여하는 사람)
    // 대여 물건 목록,신청 상세 내용 >> 화면에 보여줄 데이터
    private Long rentalId;
    private Long itemId;
    private Long memberId;

    private String lenderUsername; // member
    private String lenderName; // member
    private String itemTitle; // item
    private String itemImageUrl; // item
    private LocalDateTime requestedAt;
    private LocalDateTime rentalStartDate;
    private LocalDateTime rentalEndDate;

    private String requestContent;
    private LocalDateTime updatedAt;

    private String rentalStatus;
    private LocalDateTime returnedAt;

    // [금액 조회 관련 추가 필드]
    // 1. 물품에 등록된 1일 대여료 (예: 10,000원)
    private Integer dailyPrice;
    // 2. 신청한 대여 일수 (양 끝 날짜 포함, 예: 12-02 ~ 12-03 → 2일)
    private long rentalDays;
    // 3. 화면에 보여줄 최종 총 대여 금액
    //    - 승인 후(RentalPayment가 존재)에는 승인 당시 고정 저장된 확정 금액(payment.getAmount())을 사용
    //    - 승인 전(RentalPayment가 없음)에는 현재 1일 대여료 × 대여 일수로 계산한 예상 금액을 사용
    private Integer totalAmount;
    // 4. 소유자 승인으로 결제 금액이 확정되었는지 여부 (true면 물품 가격이 바뀌어도 이 금액이 고정됨)
    private boolean paymentFixed;
    // 5. 실제로 토스 결제까지 완료되었는지 여부 (payment.getPaidAt() != null)
    private boolean paymentConfirmed;

    // 기존 1개 인자 생성자도 유지합니다 (결제 정보가 없는 경우에도 기존 호출 코드가 깨지지 않도록 함).
    public RentalBorrowerResponseDto(RentalEntity rental) {
        this(rental, null);
    }

    // Entity 데이터와 결제 정보(RentalPayment)를 함께 받아 DTO로 변환하는 생성자
    public RentalBorrowerResponseDto(RentalEntity rental, RentalPayment payment){
        this.rentalId=rental.getId();
        this.itemId=rental.getItem().getId();
        this.memberId=rental.getMember().getId();

        this.lenderName=rental.getItem().getMember().getName();
        this.lenderUsername=rental.getItem().getMember().getUsername();
        this.itemTitle=rental.getItem().getTitle();
        this.itemImageUrl=rental.getItem().getImageUrl();
        this.requestedAt=rental.getRequestedAt();
        this.rentalStartDate=rental.getRentalStartDate();
        this.rentalEndDate=rental.getRentalEndDate();

        this.requestContent=rental.getRequestContent();
        this.updatedAt=rental.getUpdatedAt();

        this.rentalStatus=rental.getRentalStatus();
        this.returnedAt=rental.getReturnedAt();

        // [금액/일수 세팅]
        this.rentalDays = rental.calculateRentalDays();
        // 승인된 건(payment != null)은 확정 총액 ÷ 대여 일수로 '승인 당시 1일 대여료'를 구합니다.
        // 이렇게 하면 승인 뒤에 소유자가 물품 1일 대여료를 수정해도 목록의 "총액 (1일 가격x일수)"가 어긋나지 않습니다.
        // 아직 승인 전(payment == null)이면 현재 물품의 1일 대여료를 사용합니다.
        if (payment != null && this.rentalDays > 0) {
            this.dailyPrice = (int) (payment.getAmount() / this.rentalDays);
        } else {
            this.dailyPrice = rental.getItem().getPrice();
        }
        this.paymentFixed = payment != null;
        this.paymentConfirmed = payment != null && payment.getPaidAt() != null;
        // 승인되어 결제 레코드가 생성된 건은 저장된 확정 금액을 우선 사용하고,
        // 아직 결제 레코드가 없는 대기/거절 건 등은 "1일 대여료 × 대여 일수"로 예상 금액을 계산합니다.
        this.totalAmount = payment != null ? payment.getAmount() : rental.calculateTotalAmount();
    }

}
