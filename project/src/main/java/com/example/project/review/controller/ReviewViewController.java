package com.example.project.review.controller;

import com.example.project.review.dto.ReviewResponse;
import com.example.project.review.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/reviews")
@RequiredArgsConstructor
public class ReviewViewController {

    private final ReviewService reviewService;

    // 후기 작성 페이지 렌더링 (GET /reviews/page)
    @GetMapping("/page")
    public String reviewPage() {
        return "review/review"; // templates/review/review.html 을 찾아감 (.html 제외)
    }

    // 2. [추가] 특정 물품의 리뷰 목록 페이지 렌더링 (예: /reviews/items/1)
    @GetMapping("/items/{itemId}")
    public String reviewListByItem(@PathVariable Long itemId, Model model) {
        List<ReviewResponse> reviews = reviewService.getReviewsByItem(itemId);

        model.addAttribute("itemId", itemId);
        model.addAttribute("reviews", reviews);

        return "review/review-list"; // templates/review/review-list.html 파일
    }
}