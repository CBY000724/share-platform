package com.example.project.review.repository;

import com.example.project.review.dto.ReviewSummary;
import com.example.project.review.entity.ReviewEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ReviewRepository extends JpaRepository<ReviewEntity, Long> {

    @Query("""
            SELECT new com.example.project.review.dto.ReviewSummary(
                COUNT(r), AVG(CASE WHEN r.rating BETWEEN 1 AND 5 THEN r.rating ELSE NULL END))
            FROM ReviewEntity r
            WHERE r.rental.item.id = :itemId
            """)
    ReviewSummary summarizeByItemId(@Param("itemId") Long itemId);

    Page<ReviewEntity> findByRental_Item_Id(Long itemId, Pageable pageable);

    // 대여 ID로 연결된 후기 한 건을 조회합니다.
    Optional<ReviewEntity> findByRentalId(Long rentalId);

    // 마이페이지: 회원 ID로 리뷰를 찾고 연결된 물품도 함께 가져옵니다.
    @Query(value = "SELECT r FROM ReviewEntity r JOIN FETCH r.rental rental JOIN FETCH rental.item WHERE rental.member.id = :memberId",
           countQuery = "SELECT COUNT(r) FROM ReviewEntity r WHERE r.rental.member.id = :memberId")
    Page<ReviewEntity> findMyReviews(@Param("memberId") Long memberId, Pageable pageable);
}
