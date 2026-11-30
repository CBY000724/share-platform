package com.example.project.payment.entity;

// 어떤 대여 신청의 결제인지 연결할 때 사용하는 대여 엔티티입니다.
import com.example.project.rental.entity.RentalEntity;
// 결제 객체를 DB 테이블, 컬럼, 대여와의 1대1 관계로 매핑하는 JPA 어노테이션입니다.
import jakarta.persistence.*;
// JPA용 기본 생성자의 접근 범위를 protected로 제한합니다.
import lombok.AccessLevel;
// 서비스와 화면에서 결제 정보를 읽을 수 있도록 getter를 생성합니다.
import lombok.Getter;
// DB에서 객체를 복원할 때 JPA가 사용할 인자 없는 생성자를 생성합니다.
import lombok.NoArgsConstructor;

// 결제가 확인된 시각을 기록합니다.
import java.time.LocalDateTime;
// 각 결제 시도에 고유한 주문번호를 발급합니다.
import java.util.UUID;

// 대여 상태와 별도로 주문번호, 확정 금액, 토스 결제 키, 완료 시각을 DB에 보관합니다.
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RentalPayment {
    // 카드 결제 시작 전에 확인하는 최소 결제 금액입니다.
    public static final int MIN_CARD_AMOUNT = 100;

    // 대여 ID를 결제의 기본 키로 사용해 신청당 결제 레코드 한 건을 유지합니다.
    @Id
    @Column(name = "rental_id")
    private Long rentalId;

    // @MapsId는 위 기본 키와 아래 대여 외래 키를 같은 컬럼으로 연결합니다.
    // LAZY는 실제로 rental을 사용할 때 대여 정보를 읽도록 지정합니다.
    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "rental_id")
    private RentalEntity rental;

    // 토스에 전달하는 주문번호입니다. 대여 ID와 별도로 만들고 중복 저장을 막습니다.
    @Column(nullable = false, unique = true, length = 64)
    private String orderId;

    // 승인할 때 확정한 건당 결제 금액입니다. 이후 물품 가격이 수정돼도 이 주문 금액은 유지됩니다.
    @Column(nullable = false)
    private int amount;

    // 토스 인증 후 받은 결제 건 식별자입니다. 승인 결과를 다시 확인할 때도 이 값을 사용합니다.
    @Column(length = 200)
    private String paymentKey;

    // 값이 저장돼 있으면 서버가 토스에서 결제 완료를 확인한 상태입니다.
    private LocalDateTime paidAt;

    // 대여와 금액을 고정하고 첫 결제에 사용할 주문번호를 생성합니다.
    public RentalPayment(RentalEntity rental, int amount) {
        this.rental = rental;
        this.amount = amount;
        this.orderId = UUID.randomUUID().toString();
    }

    // 토스 인증 값을 기록합니다. 이 단계에서는 결제 완료 시각이나 대여 상태를 바꾸지 않습니다.
    public void authorize(String paymentKey) {
        this.paymentKey = paymentKey;
    }

    // PG에서 결제 실패가 확정됐을 때만 이전 인증 값을 비우고, 같은 금액의 새 주문번호를 발급합니다.
    public void retryWithNewOrder() {
        this.paymentKey = null;
        this.orderId = UUID.randomUUID().toString();
    }

    // 결제 서비스가 PG 완료를 검증한 뒤 호출합니다. 한 트랜잭션에서 결제 완료 시각과 대여 상태를 저장합니다.
    public void complete() {
        this.paidAt = LocalDateTime.now();
        rental.updateRentalStatus("대여중");
    }
}
