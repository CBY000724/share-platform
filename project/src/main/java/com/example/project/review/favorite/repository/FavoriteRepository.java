package com.example.project.review.favorite.repository;

import com.example.project.item.entity.ItemEntity;
import com.example.project.review.favorite.entity.FavoriteEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FavoriteRepository extends JpaRepository<FavoriteEntity, Long> {
    @Query("""
            select i from FavoriteEntity f join f.item i left join fetch i.category c
            where f.member.id = :memberId and (:categoryId is null or c.id = :categoryId)
            order by f.id desc
            """)
    List<ItemEntity> findItemsByMemberId(@Param("memberId") Long memberId, @Param("categoryId") Long categoryId);

    boolean existsByMemberIdAndItemId(Long memberId, Long itemId);

    @Modifying
    @Query("delete from FavoriteEntity f where f.member.id = :memberId and f.item.id = :itemId")
    void deleteFavorite(@Param("memberId") Long memberId, @Param("itemId") Long itemId);
}
