package com.example.project.review.controller;

import com.example.project.review.dto.ReviewCreateRequest;
import com.example.project.review.dto.ReviewResponse;
import com.example.project.review.dto.ReviewUpdateRequest;
import com.example.project.review.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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

    // 일반 폼으로 등록하고 새로고침 시 중복 제출을 피하도록 목록으로 이동합니다.
    @PostMapping
    public String createReview(@ModelAttribute ReviewCreateRequest request, Principal principal,
                               RedirectAttributes flash) {
        try {
            reviewService.createReview(principal.getName(), request);
        } catch (ResponseStatusException error) {
            if (error.getStatusCode() != HttpStatus.BAD_REQUEST || request.getRentalId() == null) {
                throw error;
            }
            flash.addAttribute("rentalId", request.getRentalId());
            flash.addFlashAttribute("error", error.getReason());
            flash.addFlashAttribute("content", request.getContent());
            flash.addFlashAttribute("rating", request.getRating());
            return "redirect:/reviews/page";
        }
        flash.addFlashAttribute("message", "후기가 등록되었습니다.");
        return "redirect:/reviews";
    }

    @GetMapping("/{id}/edit")
    public String editPage(@PathVariable Long id, Principal principal, Model model) {
        ReviewResponse review = reviewService.getReviewForEdit(id, principal.getName());
        model.addAttribute("reviewId", id);
        if (!model.containsAttribute("content")) {
            model.addAttribute("content", review.getContent());
            model.addAttribute("rating", review.getRating());
        }
        return "review/review";
    }

    @PostMapping("/{id}/edit")
    public String updateReview(@PathVariable Long id, @ModelAttribute ReviewUpdateRequest request,
                               Principal principal, RedirectAttributes flash) {
        try {
            reviewService.updateReview(id, principal.getName(), request);
        } catch (ResponseStatusException error) {
            if (error.getStatusCode() != HttpStatus.BAD_REQUEST) {
                throw error;
            }
            flash.addFlashAttribute("error", error.getReason());
            flash.addFlashAttribute("content", request.getContent());
            flash.addFlashAttribute("rating", request.getRating());
            return "redirect:/reviews/" + id + "/edit";
        }
        flash.addFlashAttribute("message", "후기가 수정되었습니다.");
        return "redirect:/reviews/" + id;
    }

    @PostMapping("/{id}/delete")
    public String deleteReview(@PathVariable Long id, Principal principal, RedirectAttributes flash) {
        reviewService.deleteReview(id, principal.getName());
        flash.addFlashAttribute("message", "후기가 삭제되었습니다.");
        return "redirect:/reviews";
    }

    // 전체 후기 목록과 단건 화면에서 같은 후기 카드를 사용합니다.
    @GetMapping
    public String allReviews(Principal principal, Model model) {
        return showReviews(reviewService.getAllReviews(), principal, model);
    }

    @GetMapping("/{id}")
    public String reviewDetail(@PathVariable Long id, Principal principal, Model model) {
        model.addAttribute("detail", true);
        return showReviews(List.of(reviewService.getReview(id)), principal, model);
    }

    @GetMapping("/items/{itemId}")
    public String reviewListByItem(@PathVariable Long itemId, Principal principal, Model model) {
        model.addAttribute("itemId", itemId);
        return showReviews(reviewService.getReviewsByItem(itemId), principal, model);
    }

    private String showReviews(List<ReviewResponse> reviews, Principal principal, Model model) {
        model.addAttribute("reviews", reviews);
        if (principal != null) {
            model.addAttribute("currentMemberId", reviewService.getCurrentMemberId(principal.getName()));
        }
        return "review/reviewList";
    }
}
