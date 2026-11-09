package com.example.project.item.dto;

import com.example.project.item.entity.ItemEntity;
import lombok.Getter;

// JSON과 화면에 필요한 값만 전달합니다. 회원 Entity와 비밀번호는 포함하지 않습니다.
@Getter
public class ItemViewDto {
    private final Long id;
    private final String title;
    private final String description;
    private final Integer price;
    private final String imageUrl;
    private final Long categoryId;
    private final String categoryName;
    private final Long ownerId;

    public ItemViewDto(ItemEntity item) {
        this.id = item.getId();
        this.title = item.getTitle();
        this.description = item.getDescription();
        this.price = item.getPrice();
        this.imageUrl = item.getImageUrl();
        if (item.getCategory() != null) {
            this.categoryId = item.getCategory().getId();
            this.categoryName = item.getCategory().getName();
        } else {
            this.categoryId = null;
            this.categoryName = "미분류";
        }
        if (item.getMember() != null) {
            this.ownerId = item.getMember().getId();
        } else {
            this.ownerId = null;
        }
    }
}
