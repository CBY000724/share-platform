package com.example.project.rental.repository;

import com.example.project.rental.dto.RentalLenderResponseDto;
import com.example.project.rental.entity.RentalEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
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

    // 같은 물건에 들어온 신청 목록 조회, 특정 상태, 새신청기간과 겹치는 기존 대여 기간
    // 기존 시작일이 새 종료일보다 이전이거나 같고, 기존 종료일이 새 시작일보다 이후이거나 같음
//    List<RentalEntity>
//    findByItem_IdAndRentalStatusAndRentalStartDateLessThanEqualAndRentalEndDateGreaterThanEqual(
//            Long item_id, String rentalStatus,
//            LocalDateTime rentalStartDate, LocalDateTime rentalEndDate);
    // 이렇게 메서드명이 길 때 @Query 사용
    @Query("""
        SELECT r FROM RentalEntity r
        WHERE r.item.id=:itemId
        AND r.rentalStatus IN :statuses
        AND r.rentalStartDate <=:endDate
        AND r.rentalEndDate >=:startDate
    """)
    List<RentalEntity> findOverlappingRentals(
            @Param("itemId") Long itemId,
            @Param("statuses") List<String> statuses,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
}
