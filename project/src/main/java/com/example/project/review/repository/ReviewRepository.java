package com.example.project.review.repository;

import com.example.project.review.entity.ReviewEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<ReviewEntity, Long> {

    List<ReviewEntity> findByItemId(Long itemId);

    Page<ReviewEntity> findByItemId(Long itemId, Pageable pageable);

    // 대여 ID로 연결된 후기 한 건을 조회합니다.
    Optional<ReviewEntity> findByRentalId(Long rentalId);

    // 마이페이지: 회원 ID로 리뷰를 찾고 연결된 물품도 함께 가져옵니다.
    // JPQL은 테이블명 대신 Entity와 필드명(r.item, r.member.id)을 사용합니다.
    // FETCH는 Service가 DTO를 만들 때 추가 조회 없이 물품명을 읽게 합니다.
    @Query(value = "SELECT r FROM ReviewEntity r JOIN FETCH r.item JOIN FETCH r.rental WHERE r.member.id = :memberId",
           countQuery = "SELECT COUNT(r) FROM ReviewEntity r WHERE r.member.id = :memberId")
    Page<ReviewEntity> findMyReviews(@Param("memberId") Long memberId, Pageable pageable);

    default List<ReviewEntity> findMyReviews(Long memberId) {
        return findMyReviews(memberId, Pageable.unpaged(Sort.by(Sort.Direction.DESC, "id"))).getContent();
    }
}
