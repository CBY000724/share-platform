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

import java.security.Principal;
import java.util.List;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    // 검증 실패도 성공 응답과 같은 JSON 구조로 반환합니다.
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiResponse<Void>> handleReviewError(ResponseStatusException error) {
        return ResponseEntity.status(error.getStatusCode())
                .body(new ApiResponse<>(false, error.getReason(), null));
    }

    // C: 로그인한 사용자 이름을 서버에서 가져와 작성자를 결정합니다.
    @PostMapping
    public ResponseEntity<ApiResponse<ReviewResponse>> createReview(
            Principal principal,
            @RequestBody ReviewCreateRequest request) {
        ReviewResponse response = reviewService.createReview(principal.getName(), request);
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

    // U: 서비스가 수정 요청자와 저장된 후기 작성자를 비교할 수 있도록 로그인 이름을 넘깁니다.
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ReviewResponse>> updateReview(
            @PathVariable Long id,
            Principal principal,
            @RequestBody ReviewUpdateRequest request) {
        ReviewResponse response = reviewService.updateReview(id, principal.getName(), request);
        return ResponseEntity.ok(new ApiResponse<>(true, "후기가 수정되었습니다.", response));
    }

    // D: 서비스에서 작성자를 확인한 뒤 후기를 삭제합니다.
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteReview(@PathVariable Long id, Principal principal) {
        reviewService.deleteReview(id, principal.getName());
        return ResponseEntity.ok(new ApiResponse<>(true, "후기가 삭제되었습니다.", null));
    }
}
