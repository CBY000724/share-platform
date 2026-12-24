package com.example.project.rental.entity;


import com.example.project.item.entity.ItemEntity;
import com.example.project.member.entity.MemberEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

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

    // =========================================================================
    // [금액/일수 계산 공통 로직]
    // 승인·결제·목록/상세 조회가 모두 똑같은 기준으로 일수와 총 금액을 계산하도록
    // 계산식을 엔티티 한 곳에 모아둡니다. (화면 JS와도 동일한 기준 사용)
    // =========================================================================

    // [1] 이 대여 신청의 대여 일수를 계산합니다. (양 끝 날짜 포함 기준)
    // 예: 12월 2일 ~ 12월 3일 → (3 - 2) + 1 = 2일
    public long calculateRentalDays() {
        return calculateRentalDays(this.rentalStartDate, this.rentalEndDate);
    }

    // 신청서를 아직 엔티티로 만들기 전(저장/수정 검증 단계)에도 같은 공식으로 일수를 구할 수 있도록 static 메서드로 제공합니다.
    public static long calculateRentalDays(LocalDateTime startDate, LocalDateTime endDate) {
        // 시작일이나 종료일이 비어 있으면 일수를 계산할 수 없으므로 0을 반환합니다.
        if (startDate == null || endDate == null) {
            return 0;
        }
        // 시간(00:00, 23:59)은 제외하고 날짜(년-월-일)만 꺼내서 일수 차이를 구합니다.
        // ChronoUnit.DAYS.between(12-02, 12-03)은 1이 나오므로, 시작일과 종료일을 모두 포함하기 위해 + 1을 합니다.
        long days = ChronoUnit.DAYS.between(startDate.toLocalDate(), endDate.toLocalDate()) + 1;
        // 종료일이 시작일보다 앞서는 잘못된 데이터라면 음수가 나오지 않도록 0을 반환합니다.
        return Math.max(days, 0);
    }

    // [2] 현재 연결된 물품의 1일 대여료(item.getPrice())를 기준으로 예상 총 대여 금액을 계산합니다.
    public Integer calculateTotalAmount() {
        if (this.item == null) {
            return null;
        }
        return calculateTotalAmount(this.item.getPrice());
    }

    // [3] 승인 시점처럼 잠금 조회한 최신 물품 1일 대여료(dailyPrice)를 직접 전달받아 총 금액을 계산합니다.
    public Integer calculateTotalAmount(Integer dailyPrice) {
        return calculateTotalAmount(dailyPrice, this.rentalStartDate, this.rentalEndDate);
    }

    // [4] 1일 대여료 × 대여 일수로 총 금액을 계산합니다.
    // 주의: int * int를 바로 곱하면 int 최대값(약 21억)을 넘을 때 숫자가 음수로 깨지는 오버플로우가 발생할 수 있습니다.
    // 그래서 범위가 훨씬 넓은 long 타입으로 먼저 곱한 뒤, 결제 금액(int)에 안전하게 들어가는지 검사합니다.
    public static Integer calculateTotalAmount(Integer dailyPrice, LocalDateTime startDate, LocalDateTime endDate) {
        long rentalDays = calculateRentalDays(startDate, endDate);
        // 1일 대여료가 없거나 대여 일수가 0 이하이면 금액을 계산할 수 없습니다.
        if (dailyPrice == null || rentalDays <= 0) {
            return null;
        }
        // long 타입으로 안전하게 곱셈 수행 (1일 대여료 × 대여 일수)
        long totalAmount = (long) dailyPrice * rentalDays;
        // 결제 테이블(RentalPayment.amount)과 토스 결제 요청 금액은 int 범위 안이어야 하므로 초과 시 예외를 발생시킵니다.
        if (totalAmount > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("결제 가능한 금액 범위를 초과했습니다. 대여 기간을 다시 확인해 주세요.");
        }
        return (int) totalAmount;
    }
}
