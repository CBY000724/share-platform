package com.example.project.review.controller;


import com.example.project.review.dto.ApiResponse;
import com.example.project.review.dto.ReviewCreateRequest;
import com.example.project.review.dto.ReviewResponse;
import com.example.project.review.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    public ResponseEntity<ApiResponse<ReviewResponse>> createReview(
            // 실제 프로젝트에서는 Spring Security의 @AuthenticationPrincipal 등을 통해
            // 로그인된 사용자의 ID를 주입받아 사용합니다. (여기서는 예시로 @RequestParam 사용)
            @RequestParam Long memberId,
            @RequestBody ReviewCreateRequest request) {


        ReviewResponse response = reviewService.createReview(memberId, request);

        ApiResponse<ReviewResponse> apiResponse = new ApiResponse<>(true, "후기가 성공적으로 등록되었습니다.", response);
        return ResponseEntity.status(HttpStatus.CREATED).body(apiResponse);
    }
    @GetMapping("/page")
    public String reviewPage() {
        return "review/review.html"; // templates/review.html을 찾아감
    }


}
