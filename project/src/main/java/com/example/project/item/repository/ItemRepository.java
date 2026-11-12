package com.example.project.item.repository;

import com.example.project.item.entity.ItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Pageable;
import java.util.List;

@Repository
public interface ItemRepository  extends JpaRepository<ItemEntity, Long> {
    //특정 카테고리의 아이템들만 조회
    List<ItemEntity> findByCategoryId(Long categoryId, Pageable pageable);

    // 특정 카테고리의 전체 상품 조회
    List<ItemEntity> findByCategoryId(Long categoryId);

    // 마이페이지: 등록한 회원의 물품만 최신순으로 조회합니다.
    List<ItemEntity> findByMemberIdOrderByIdDesc(Long memberId);

    // 제목으로 아이템 검색
    List<ItemEntity> findByTitleContaining(String title);


}



