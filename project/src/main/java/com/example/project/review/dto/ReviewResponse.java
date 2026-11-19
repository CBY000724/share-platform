package com.example.project.review.dto;


import com.example.project.review.entity.ReviewEntity;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class ReviewResponse {
    private Long id;
    private Long memberId;
    private String memberName;
    private Long itemId;
    private Long rentalId;
    private String content;
    private int rating;
    private String itemTitle;
    private String itemImageUrl;
    private LocalDateTime rentalStartDate;
    private LocalDateTime rentalEndDate;

    public ReviewResponse(ReviewEntity reviewEntity) {
        this.id = reviewEntity.getId();
        this.memberId = reviewEntity.getMember().getId();
        this.memberName = reviewEntity.getMember().getName();
        this.itemId = reviewEntity.getItem().getId();
        this.rentalId = reviewEntity.getRental().getId();
        this.rentalStartDate = reviewEntity.getRental().getRentalStartDate();
        this.rentalEndDate = reviewEntity.getRental().getRentalEndDate();
        this.content = reviewEntity.getContent();
        this.rating = reviewEntity.getRating();
    }

    public static ReviewResponse withRentalDetails(ReviewEntity review) {
        ReviewResponse response = new ReviewResponse(review);
        response.itemTitle = review.getItem().getTitle();
        response.itemImageUrl = review.getItem().getImageUrl();
        return response;
    }
}
