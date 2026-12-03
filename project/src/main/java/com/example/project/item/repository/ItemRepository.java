package com.example.project.item.repository;

import com.example.project.item.entity.ItemEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;

@Repository
public interface ItemRepository  extends JpaRepository<ItemEntity, Long> {
    // 상세 화면에 표시하는 카테고리와 소유자도 함께 읽습니다 (OSIV 비활성화 대응).
    @Query("SELECT i FROM ItemEntity i LEFT JOIN FETCH i.category LEFT JOIN FETCH i.member WHERE i.id = :id")
    Optional<ItemEntity> findDetailById(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT i FROM ItemEntity i WHERE i.id = :id")
    Optional<ItemEntity> findByIdForUpdate(@Param("id") Long id);

    //특정 카테고리의 아이템들만 조회
    List<ItemEntity> findByCategoryId(Long categoryId, Pageable pageable);

    // 마이페이지: 등록한 회원의 물품만 최신순으로 조회합니다.
    // 카테고리 이름도 화면에서 사용하므로 함께 조회합니다. 미분류 물품도 유지합니다.
    @Query("SELECT i FROM ItemEntity i LEFT JOIN FETCH i.category WHERE i.member.id = :memberId ORDER BY i.id DESC")
    List<ItemEntity> findByMemberIdOrderByIdDesc(@Param("memberId") Long memberId);

    // 제목으로 아이템 검색
    List<ItemEntity> findByTitleContaining(String title);


}



