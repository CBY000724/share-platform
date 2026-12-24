package com.example.project.rental.repository;

import com.example.project.rental.entity.RentalChatMessageEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RentalChatMessageRepository extends JpaRepository<RentalChatMessageEntity, Long> {

    // 특정 대여 건(rentalId)의 채팅 메시지 전체를 오래된 순으로 조회
    // JOIN FETCH m.sender: 보낸 회원 정보도 SQL 1번에 같이 가져옴 (추가 SELECT 방지)
    @Query("""
            SELECT m FROM RentalChatMessageEntity m
            JOIN FETCH m.sender
            WHERE m.rental.id = :rentalId
            ORDER BY m.id ASC
            """)
    List<RentalChatMessageEntity> findByRentalIdWithSender(@Param("rentalId") Long rentalId);
}
