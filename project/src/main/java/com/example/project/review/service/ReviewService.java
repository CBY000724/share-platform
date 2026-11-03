package com.example.project.review.service;


import com.example.project.member.entity.MemberEntity;
import com.example.project.member.repository.MemberRepository;
import com.example.project.item.entity.ItemEntity;
import com.example.project.item.repository.ItemRepository;
import com.example.project.rental.entity.RentalEntity;
import com.example.project.rental.repository.RentalRepository;
import com.example.project.review.dto.ReviewCreateRequest;
import com.example.project.review.dto.ReviewResponse;
import com.example.project.review.entity.ReviewEntity;
import com.example.project.review.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final MemberRepository memberRepository;
    private final ItemRepository itemRepository;
    private final RentalRepository rentalRepository;

    @Transactional
    public ReviewResponse createReview(Long memberId, ReviewCreateRequest request) {
        // 1. 회원 조회
        MemberEntity member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 회원입니다."));

        // 2. 물품 조회
        ItemEntity item = itemRepository.findById(request.getItemId())
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 물품입니다."));

        // 3. 대여 정보 조회
        RentalEntity rental = rentalRepository.findById(request.getRentalId())
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 대여 정보입니다."));

        // (선택) 대여 완료 상태 검증 등 추가 가능

        // 4. 리뷰 엔티티 생성 및 저장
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

}
