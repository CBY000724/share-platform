package com.example.project.review.controller;

import com.example.project.review.dto.ApiResponse;
import com.example.project.review.dto.ReviewCreateRequest;
import com.example.project.review.dto.ReviewResponse;
import com.example.project.review.dto.ReviewUpdateRequest;
import com.example.project.review.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews") // 👈 이 부분을 /api/reviews로 변경합니다!
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    // C: 후기 등록 (API용)
    @PostMapping
    public ResponseEntity<ApiResponse<ReviewResponse>> createReview(
            @RequestParam Long memberId,
            @RequestBody ReviewCreateRequest request) {
        ReviewResponse response = reviewService.createReview(memberId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "후기가 성공적으로 등록되었습니다.", response));
    }

    // R: 특정 물품의 후기 목록 조회
    @GetMapping("/item/{itemId}")
    public ResponseEntity<ApiResponse<List<ReviewResponse>>> getReviewsByItem(@PathVariable Long itemId) {
        List<ReviewResponse> responses = reviewService.getReviewsByItem(itemId);
        return ResponseEntity.ok(new ApiResponse<>(true, "후기 목록 조회 성공", responses));
    }

    // R: 단건 조회
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ReviewResponse>> getReview(@PathVariable Long id) {
        ReviewResponse response = reviewService.getReview(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "후기 조회 성공", response));
    }

    // U: 후기 수정
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ReviewResponse>> updateReview(
            @PathVariable Long id,
            @RequestBody ReviewUpdateRequest request) {
        ReviewResponse response = reviewService.updateReview(id, request);
        return ResponseEntity.ok(new ApiResponse<>(true, "후기가 수정되었습니다.", response));
    }

    // D: 후기 삭제
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteReview(@PathVariable Long id) {
        reviewService.deleteReview(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "후기가 삭제되었습니다.", null));
    }
}