package com.example.project.review.favorite.entity;

import com.example.project.item.entity.ItemEntity;
import com.example.project.member.entity.MemberEntity;
import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "favorites", uniqueConstraints = @UniqueConstraint(columnNames = {"member_id", "item_id"}))
public class FavoriteEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 회원이나 물품이 삭제되면 연결된 찜도 DB에서 삭제합니다.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private MemberEntity member;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private ItemEntity item;

    protected FavoriteEntity() {
    }

    public FavoriteEntity(MemberEntity member, ItemEntity item) {
        this.member = member;
        this.item = item;
    }
}
