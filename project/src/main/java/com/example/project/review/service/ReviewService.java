package com.example.project.review.service;

import com.example.project.member.entity.MemberEntity;
import com.example.project.member.repository.MemberRepository;
import com.example.project.item.entity.ItemEntity;
import com.example.project.item.repository.ItemRepository;
import com.example.project.rental.entity.RentalEntity;
import com.example.project.rental.repository.RentalRepository;
import com.example.project.review.dto.ReviewCreateRequest;
import com.example.project.review.dto.ReviewResponse;
import com.example.project.review.dto.ReviewUpdateRequest;
import com.example.project.review.entity.ReviewEntity;
import com.example.project.review.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final MemberRepository memberRepository;
    private final ItemRepository itemRepository;
    private final RentalRepository rentalRepository;

    // 1. 생성 (Create)
    @Transactional
    public ReviewResponse createReview(Long memberId, ReviewCreateRequest request) {
        MemberEntity member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 회원입니다."));

        ItemEntity item = itemRepository.findById(request.getItemId())
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 물품입니다."));

        RentalEntity rental = rentalRepository.findById(request.getRentalId())
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 대여 정보입니다."));

        ReviewEntity review = ReviewEntity.builder()
                .member(member)
                .item(item)
                .rental(rental)
                .content(request.getContent())
                .rating(request.getRating())
                .build();

        ReviewEntity savedReview = reviewRepository.save(review);
        return new ReviewResponse(savedReview);
    }

    // 2. 특정 물품의 리뷰 목록 조회 (Read - List)
    public List<ReviewResponse> getReviewsByItem(Long itemId) {
        return reviewRepository.findByItemId(itemId).stream()
                .map(ReviewResponse::new)
                .collect(Collectors.toList());
    }

    // 3. 단건 조회 (Read - Detail)
    public ReviewResponse getReview(Long id) {
        ReviewEntity review = reviewRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 후기입니다."));
        return new ReviewResponse(review);
    }

    // 4. 수정 (Update)
    @Transactional
    public ReviewResponse updateReview(Long id, ReviewUpdateRequest request) {
        ReviewEntity review = reviewRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 후기입니다."));

        // JPA Dirty Checking(변경 감지)을 통한 수정
        review.updateContentAndRating(request.getContent(), request.getRating());

        return new ReviewResponse(review);
    }

    // 5. 삭제 (Delete)
    @Transactional
    public void deleteReview(Long id) {
        ReviewEntity review = reviewRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 후기입니다."));
        reviewRepository.delete(review);
    }

    // 6. 전체 조회 추가 (AllList)
    // 모든 리뷰 목록 조회
    public List<ReviewResponse> getAllReviews() {
        return reviewRepository.findAll().stream()
                .map(ReviewResponse::new)
                .collect(Collectors.toList());
    }
}