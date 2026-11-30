package com.example.project.rental.repository;

import com.example.project.rental.entity.RentalChatMessageEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RentalChatMessageRepository extends JpaRepository<RentalChatMessageEntity,Long> {
    // 1. 채팅창 처음 열 때: 특정 대여 건(rentalId)의 전체 메시지 조회 (오래된 순)
    // JPA >> List<RentalChatMessageEntity> findByRental_IdOrderByIdAsc(Long rentalId);
    // @Query >> JOIN FETCH m.sender 로 보낸 사람(MemberEntity) 정보까지 SQL 한 번에 같이 조회 (N+1 방지)
    @Query("""
            SELECT m FROM RentalChatMessageEntity m
            JOIN FETCH m.sender
            WHERE m.rental.id = :rentalId
            ORDER BY m.id ASC
            """)
    List<RentalChatMessageEntity> findByRentalIdWithSender(@Param("rentalId") Long rentalId);

    // 2. 1초 폴링할 때: 마지막으로 본 메시지 번호(afterId)보다 큰 새 메시지만 조회
    // JPA >> List<RentalChatMessageEntity> findByRental_IdAndIdGreaterThanOrderByIdAsc(Long rentalId, Long afterId);
    // @Query >> 메서드 이름이 너무 길어지는 것을 줄이고, JOIN FETCH로 보낸 사람까지 한 번에 조회
    @Query("""
        SELECT m FROM RentalChatMessageEntity m
        JOIN FETCH m.sender
        WHERE m.rental.id = :rentalId
          AND m.id > :afterId
        ORDER BY m.id ASC
        """)
    List<RentalChatMessageEntity> findByRentalIdAfterIdWithSender(
            @Param("rentalId") Long rentalId,
            @Param("afterId") Long afterId
    );
}
