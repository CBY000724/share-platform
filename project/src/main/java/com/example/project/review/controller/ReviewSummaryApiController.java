package com.example.project.review.controller;

import com.example.project.review.dto.ReviewPeriod;
import com.example.project.review.dto.ReviewSummary;
import com.example.project.review.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ReviewSummaryApiController {
    private final ReviewService reviews;

    @GetMapping("/api/items/{itemId}/review-summary")
    public ReviewSummary getSummary(@PathVariable Long itemId,
                                    @RequestParam(defaultValue = "ALL") ReviewPeriod period) {
        return reviews.getReviewSummary(itemId, period);
    }
}
