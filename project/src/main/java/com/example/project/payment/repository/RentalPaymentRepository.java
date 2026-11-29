package com.example.project.payment.repository;

// 이 저장소가 조회하고 저장하는 결제 엔티티입니다.
import com.example.project.payment.entity.RentalPayment;
// 기본 키 조회와 저장 같은 표준 JPA 메서드를 제공합니다.
import org.springframework.data.jpa.repository.JpaRepository;

// 기본 키는 대여 ID(Long)입니다. 메서드 이름을 보고 Spring Data JPA가 존재 여부 쿼리를 생성합니다.
public interface RentalPaymentRepository extends JpaRepository<RentalPayment, Long> {
    // 대여 신청을 취소할 때 결제 인증 값이 이미 들어왔는지 확인합니다.
    // 인증 값이 있으면 PG 승인 결과를 확인한 뒤 다음 단계로 진행하도록 취소를 보류합니다.
    boolean existsByRentalIdAndPaymentKeyIsNotNull(Long rentalId);
}
