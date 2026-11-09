package com.example.project.review.controller;

import com.example.project.review.dto.ReviewCreateRequest;
import com.example.project.review.dto.ReviewResponse;
import com.example.project.review.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/reviews")
@RequiredArgsConstructor
public class ReviewViewController {

    private final ReviewService reviewService;

    // 후기 작성 페이지 렌더링 (GET /reviews/page?rentalId=...)
    @GetMapping("/page")
    public String reviewPage(@RequestParam(name = "rentalId", required = false) Long rentalId,
                             Principal principal, Model model) {
        // 작성할 대여를 선택하지 않은 경우 내 대여 목록으로 돌아갑니다.
        if (rentalId == null) {
            return "redirect:/rental/borrower-list";
        }

        // 작성 화면에서도 대여자, 반납 상태, 중복 여부를 검사합니다.
        model.addAttribute("itemTitle", reviewService.getReviewableItemTitle(rentalId, principal.getName()));
        model.addAttribute("rentalId", rentalId);
        return "review/review"; // templates/review/review.html 을 찾아감 (.html 제외)
    }

    // [추가] 전체 리뷰 목록 페이지 (/reviews 또는 /reviews/all)
    @GetMapping
    public String allReviews(Model model) {
        List<ReviewResponse> reviews = reviewService.getAllReviews();
        model.addAttribute("reviews", reviews);
        model.addAttribute("isAll", true); // 전체 목록인지 구분용 (선택사항)

        return "review/reviewList"; // templates/review/reviewList.html 재사용
    }

    // [추가] 폼 제출(POST)을 받아 처리하고 전체 목록으로 리다이렉트하는 메서드
    @PostMapping("/form")
    public String createReviewFromForm(Principal principal,
                                       @ModelAttribute ReviewCreateRequest request) {
        // 폼 제출도 로그인한 사용자 이름으로 같은 등록 검증을 거칩니다.
        reviewService.createReview(principal.getName(), request);

        // 등록 성공 후 전체 리뷰 목록 페이지로 이동
        return "redirect:/reviews";
    }

    // 2. [추가] 특정 물품의 리뷰 목록 페이지 렌더링 (예: /reviews/items/1)
    @GetMapping("/items/{itemId}")
    public String reviewListByItem(@PathVariable Long itemId, Model model) {
        List<ReviewResponse> reviews = reviewService.getReviewsByItem(itemId);

        model.addAttribute("itemId", itemId);
        model.addAttribute("reviews", reviews);

        return "review/reviewList"; // templates/review/reviewList.html 파일
    }
}
