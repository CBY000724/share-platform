package com.example.project.review.service;

import com.example.project.member.entity.MemberEntity;
import com.example.project.member.repository.MemberRepository;
import com.example.project.rental.entity.RentalEntity;
import com.example.project.rental.repository.RentalRepository;
import com.example.project.review.dto.ReviewCreateRequest;
import com.example.project.review.dto.ReviewResponse;
import com.example.project.review.dto.ReviewSummary;
import com.example.project.review.dto.ReviewUpdateRequest;
import com.example.project.review.entity.ReviewEntity;
import com.example.project.review.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final MemberRepository memberRepository;
    private final RentalRepository rentalRepository;

    // 작성 화면에는 서버가 대여 내역에서 조회한 물품명을 보여줍니다.
    public String getReviewableItemTitle(Long rentalId, String username) {
        return findReviewableRental(rentalId, findCurrentMember(username)).getItem().getTitle();
    }

    @Transactional
    public Long createReview(String username, ReviewCreateRequest request) {
        MemberEntity member = findCurrentMember(username);
        // 등록할 때도 본인 대여인지와 반납 상태를 확인합니다.
        RentalEntity rental = findReviewableRental(request.getRentalId(), member);

        Optional<ReviewEntity> existingReview = reviewRepository.findByRentalId(rental.getId());
        if (existingReview.isPresent()) {
            ReviewEntity review = existingReview.get();
            if (!review.getMember().getId().equals(member.getId())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "이 대여 건에는 이미 후기가 있습니다.");
            }
            return review.getId();
        }

        validateReviewInput(request.getContent(), request.getRating());
        ReviewEntity review = new ReviewEntity(member, rental, request.getContent(), request.getRating());
        return reviewRepository.saveAndFlush(review).getId();
    }

    private RentalEntity findReviewableRental(Long rentalId, MemberEntity member) {
        if (rentalId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "대여 ID가 필요합니다.");
        }
        RentalEntity rental = rentalRepository.findById(rentalId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "존재하지 않는 대여 정보입니다."));

        // 직접 URL이나 요청 값을 바꿔도 본인이 반납한 대여 건만 작성할 수 있습니다.
        if (!rental.getMember().getId().equals(member.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "본인의 대여 건에만 후기를 작성할 수 있습니다.");
        }
        if (!"반납".equals(rental.getRentalStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "반납이 완료된 대여 건에만 후기를 작성할 수 있습니다.");
        }
        return rental;
    }

    // 로그인 이름으로 회원을 조회해 대여자나 작성자와 비교할 회원 ID를 얻습니다.
    private MemberEntity findCurrentMember(String username) {
        return memberRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "로그인한 회원을 찾을 수 없습니다."));
    }

    // 화면의 입력 제한과 별개로 작성과 수정에 같은 서버 검증을 적용합니다.
    private void validateReviewInput(String content, int rating) {
        if (rating < 1 || rating > 5) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "평점은 1점부터 5점까지 입력해 주세요.");
        }
        if (content == null || content.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "후기 내용을 입력해 주세요.");
        }
    }

    // 물품 상세에 표시할 후기 수와 평균 평점을 계산합니다.
    public ReviewSummary getReviewSummary(Long itemId) {
        List<ReviewEntity> reviews = reviewRepository.findByItemId(itemId);
        int totalRating = 0;
        int ratedCount = 0;
        for (ReviewEntity review : reviews) {
            int rating = review.getRating();
            // 기존 데이터에 잘못된 평점이 있으면 평균 계산에서 제외합니다.
            if (rating >= 1 && rating <= 5) {
                totalRating += rating;
                ratedCount++;
            }
        }

        Double averageRating = null;
        if (ratedCount > 0) {
            averageRating = (double) totalRating / ratedCount;
        }
        return new ReviewSummary(reviews.size(), averageRating);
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
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "존재하지 않는 후기입니다."));
        return new ReviewResponse(review);
    }

    public List<ReviewResponse> getMyReviews(String username) {
        Long memberId = findCurrentMember(username).getId();
        return reviewRepository.findMyReviews(memberId).stream()
                .map(ReviewResponse::withRentalDetails)
                .collect(Collectors.toList());
    }

    // 내 후기 상세와 수정 화면에서 작성자를 확인합니다.
    public ReviewResponse getMyReview(Long id, String username) {
        ReviewEntity review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "존재하지 않는 후기입니다."));
        checkReviewOwner(review, username);
        return ReviewResponse.withRentalDetails(review);
    }

    // 해당 대여 건에 로그인한 회원이 쓴 후기만 찾습니다.
    public Optional<Long> findMyReviewId(Long rentalId, String username) {
        Optional<ReviewEntity> existingReview = reviewRepository.findByRentalId(rentalId);
        if (existingReview.isEmpty()) {
            return Optional.empty();
        }
        ReviewEntity review = existingReview.get();
        if (!review.getMember().getId().equals(findCurrentMember(username).getId())) {
            return Optional.empty();
        }
        return Optional.of(review.getId());
    }

    // 4. 수정 (Update)
    @Transactional
    public ReviewResponse updateReview(Long id, String username, ReviewUpdateRequest request) {
        ReviewEntity review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "존재하지 않는 후기입니다."));

        checkReviewOwner(review, username);
        // 저장 전에 후기 입력값을 확인합니다.
        validateReviewInput(request.getContent(), request.getRating());

        // JPA Dirty Checking(변경 감지)을 통한 수정
        review.updateContentAndRating(request.getContent(), request.getRating());

        return new ReviewResponse(review);
    }

    // 5. 삭제 (Delete)
    @Transactional
    public void deleteReview(Long id, String username) {
        ReviewEntity review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "존재하지 않는 후기입니다."));
        checkReviewOwner(review, username);
        reviewRepository.delete(review);
    }

    // 수정과 삭제 전에 저장된 작성자와 로그인한 회원을 비교합니다.
    private void checkReviewOwner(ReviewEntity review, String username) {
        if (!review.getMember().getId().equals(findCurrentMember(username).getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "본인이 작성한 후기만 수정하거나 삭제할 수 있습니다.");
        }
    }

    // 6. 전체 조회 추가 (AllList)
    // 모든 리뷰 목록 조회
    public List<ReviewResponse> getAllReviews() {
        return reviewRepository.findAll().stream()
                .map(ReviewResponse::new)
                .collect(Collectors.toList());
    }
}
