package com.example.project.rental.repository;

import com.example.project.rental.dto.RentalLenderResponseDto;
import com.example.project.rental.entity.RentalEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface RentalRepository extends JpaRepository<RentalEntity,Long> {

    // 관리자 조회 전용: 기존 대여 처리에는 영향을 주지 않습니다.
    @Query("SELECT r FROM RentalEntity r JOIN FETCH r.member JOIN FETCH r.item ORDER BY r.id DESC")
    List<RentalEntity> findAllForAdmin();

    // 대여하는 회원의 대기 신청 목록 조회 (승인 전/후)
    List<RentalEntity> findByMemberIdAndRentalStatus(Long memberId, String rentalStatus);
    List<RentalEntity> findByMemberIdAndRentalStatusIn(Long memberId, List<String> rentalStatus);

    // 특정 회원이 등록한 특정 물품들의 대기 신청 목록 조회 (승인 전/후)
    List<RentalEntity> findByItem_Member_IdAndRentalStatus(Long memberId,String rentalStatus);
    List<RentalEntity> findByItem_Member_IdAndRentalStatusIn(Long memberId, List<String> rentalStatus);

    // 같은 물건에 들어온 대기 신청 목록 조회
    List<RentalEntity> findByItem_IdAndRentalStatus(Long itemId, String rentalStatus);
}
