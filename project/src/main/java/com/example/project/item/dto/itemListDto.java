package com.example.project.item.dto;

import com.example.project.item.entity.ItemEntity;
import lombok.Getter;

@Getter
public class itemListDto {

    private final Long id;
    private final String title;
    private final String description;
    private final Integer price;
    private final String imageUrl;
    private final String categoryName;
    private final Long ownerId;

    public itemListDto(ItemEntity item) {
        this.id = item.getId();
        this.title = item.getTitle();
        this.description = item.getDescription();
        this.price = item.getPrice();
        this.imageUrl = item.getImageUrl();
        this.categoryName = item.getCategory() == null ? "미분류" : item.getCategory().getName();
        this.ownerId = item.getMember() == null ? null : item.getMember().getId();
    }
}
