package com.example.project.review.dto;

import lombok.Getter;

@Getter
public class ReviewSummary {
    private final long reviewCount;
    private final Double averageRating;

    public ReviewSummary(long reviewCount, Double averageRating) {
        this.reviewCount = reviewCount;
        this.averageRating = averageRating;
    }
}
