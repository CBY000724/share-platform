package com.example.project.rental.repository;

import com.example.project.rental.entity.RentalEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface RentalRepository extends JpaRepository<RentalEntity,Long> {

    List<RentalEntity> findByMemberIdAndRentalStatus(Long memberId, String rentalStatus);

    List<RentalEntity> findByMemberIdAndRentalStatusIn(Long memberId, List<String> rentalStatus);
  
    // 관리자 조회 전용: 기존 대여 처리에는 영향을 주지 않습니다.
    @Query("SELECT r FROM RentalEntity r JOIN FETCH r.member JOIN FETCH r.item ORDER BY r.id DESC")
    List<RentalEntity> findAllForAdmin();
}
