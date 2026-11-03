package com.example.project.item.repository;

import com.example.project.item.entity.ItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ItemRepository  extends JpaRepository<ItemEntity, Long> {
    //특정 카테고리의 아이템들만 조회
    java.util.List<ItemEntity> findByCategoryId(Long categoryId);
    List<ItemEntity> findByTitleContaining(String title);



}
