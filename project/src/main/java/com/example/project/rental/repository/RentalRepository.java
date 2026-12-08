package com.example.project.rental.repository;

import com.example.project.rental.entity.RentalEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface RentalRepository extends JpaRepository<RentalEntity,Long> {

    // 목록 필터와 별도로 로그인 회원의 전체 신청 건수만 조회합니다.
    long countByMember_UsernameAndRentalStatusIn(String username, List<String> statuses);
    long countByItem_Member_UsernameAndRentalStatusIn(String username, List<String> statuses);

    // 이전의 findById는 일반 조회였습니다. 승인, 취소, 결제 확인 등이 같은 신청을 동시에 바꾸지 않도록
    // 상태 변경용 조회는 트랜잭션이 끝날 때까지 이 대여 행에 쓰기 잠금을 잡습니다.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM RentalEntity r WHERE r.id = :id")
    Optional<RentalEntity> findByIdForUpdate(@Param("id") Long id);

    // 승인 시 물품 행부터 잠그기 위해 대여 ID로 물품 ID만 읽습니다.
    // 삭제한 import: import com.example.project.item.entity.ItemEntity;
    // JPQL의 r.item은 엔티티 필드 이름이고 Java 반환 타입은 Long이므로 ItemEntity import가 필요 없습니다.
    @Query("SELECT r.item.id FROM RentalEntity r WHERE r.id = :id")
    Optional<Long> findItemIdByRentalId(@Param("id") Long id);

    // 관리자 조회 전용: 기존 대여 처리에는 영향을 주지 않습니다.
    @Query("SELECT r FROM RentalEntity r JOIN FETCH r.member JOIN FETCH r.item ORDER BY r.id DESC")
    List<RentalEntity> findAllForAdmin();

    // 채팅 권한 확인용: 대여 + 대여자 + 물품 + 소유자를 SQL 1번으로 같이 조회
    @Query("""
        SELECT r FROM RentalEntity r
        JOIN FETCH r.member
        JOIN FETCH r.item i
        JOIN FETCH i.member
        WHERE r.id = :rentalId
    """)
    Optional<RentalEntity> findByIdWithParticipants(@Param("rentalId") Long rentalId);

    // 특정 회원이 등록한 특정 물품들의 대기 신청 목록 조회 (승인 전/후)
    List<RentalEntity> findByItem_Member_IdAndRentalStatus(Long memberId,String rentalStatus);
    List<RentalEntity> findByItem_Member_IdAndRentalStatusIn(Long memberId, List<String> rentalStatus);

    // 같은 물건에 들어온 상태 중 하나의 신청 목록 조회
    List<RentalEntity> findByItem_IdAndRentalStatus(Long itemId, String rentalStatus);

    // 해당 물품의 대여 기록 중 이 상태(승인,대여중,반납)에 있는 기록을 찾음
    List<RentalEntity> findByItem_IdAndRentalStatusIn(
            Long itemId, List<String> statuses
    );

    // 서버에 저장되기 전 같은 물품의 기존 대여 기록 중에서 새로 신청한 기간과 겹치는 기록을 찾음
    // 기존 시작일이 새 종료일보다 이전이거나 같고, 기존 종료일이 새 시작일보다 이후이거나 같음
    /*
     * JPA문
     * List<RentalEntity>findByItem_IdAndRentalStatusAndRentalStartDateLessThanEqualAndRentalEndDateGreaterThanEqual(
     *      Long item_id, String rentalStatus,LocalDateTime rentalStartDate, LocalDateTime rentalEndDate);
    */
    // 메서드명이 길 때 @Query 사용해서 직접 SQL문을 작성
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

    // 대여하는 회원의 대기 신청 목록 조회 (상태/날짜 필터 가능)
    // 상태/날짜 걸러서 보여주기,날짜가 null일 때는 전체 목록 조회 (+ 달력값 유지)
    // 기존 메서드 2개 삭제 (findByMember_IdAndRentalStatus, findByMember_IdAndRentalStatusIn)
    /*
    AND (:startDate IS NULL OR r.requestedAt >= :startDate)
    AND (:endDate IS NULL OR r.requestedAt < :endDate)
    시작일·종료일이 null이면 통과(전체 조회), 값이 있으면 해당 기간(시작일 00:00 이상 ~ 종료일 다음날 00:00 미만)만 필터링
    */
    @Query("""
        SELECT r FROM RentalEntity r
        WHERE r.member.id=:memberId
        AND r.rentalStatus IN :statuses
        AND (:startDate IS NULL OR r.requestedAt >= :startDate)
        AND (:endDate IS NULL OR r.requestedAt < :endDate)
        ORDER BY r.requestedAt DESC
    """)
    List<RentalEntity> findBorrowerRentals(
            @Param("memberId") Long memberId,
            @Param("statuses") List<String> statuses,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    @Query("""
        SELECT r FROM RentalEntity r
        WHERE r.item.member.id=:memberId
        AND r.rentalStatus IN :statuses
        AND (:startDate IS NULL OR r.requestedAt >= :startDate)
        AND (:endDate IS NULL OR r.requestedAt < :endDate)
        ORDER BY r.requestedAt DESC
    """)
    List<RentalEntity> findLenderRentals(
            @Param("memberId") Long memberId,
            @Param("statuses") List<String> statuses,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
}
