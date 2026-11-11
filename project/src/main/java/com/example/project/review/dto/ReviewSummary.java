package com.example.project.review.dto;

import lombok.Getter;

@Getter
public class ReviewSummary {
    private final int reviewCount;
    private final Double averageRating;

    public ReviewSummary(int reviewCount, Double averageRating) {
        this.reviewCount = reviewCount;
        this.averageRating = averageRating;
    }
}
