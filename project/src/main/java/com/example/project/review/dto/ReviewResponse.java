package com.example.project.review.dto;


import com.example.project.review.entity.ReviewEntity;
import lombok.Getter;

@Getter
public class ReviewResponse {
    private Long id;
    private Long memberId;
    private String memberName;
    private Long itemId;
    private Long rentalId;
    private String content;
    private int rating;

    public ReviewResponse(ReviewEntity reviewEntity) {
        this.id = reviewEntity.getId();
        this.memberId = reviewEntity.getMember().getId();
        this.memberName = reviewEntity.getMember().getName();
        this.itemId = reviewEntity.getItem().getId();
        this.rentalId = reviewEntity.getRental().getId();
        this.content = reviewEntity.getContent();
        this.rating = reviewEntity.getRating();
    }
}
