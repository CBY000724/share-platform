package com.example.project.review.controller;

import com.example.project.review.dto.ReviewCreateRequest;
import com.example.project.review.dto.ReviewResponse;
import com.example.project.review.dto.ReviewUpdateRequest;
import com.example.project.review.service.ReviewService;
import com.example.project.item.service.ItemService;
import com.example.project.member.entity.MemberEntity;
import com.example.project.member.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/reviews")
@RequiredArgsConstructor
public class ReviewViewController {

    private static final int PAGE_SIZE = 10;

    private final ReviewService reviewService;
    private final ItemService itemService;
    private final MemberService memberService;

    @ModelAttribute("headerMember")
    public MemberEntity headerMember(Principal principal) {
        return principal == null ? null : memberService.findByUsername(principal.getName());
    }

    // 후기 작성 페이지 렌더링 (GET /reviews/page?rentalId=...)
    @GetMapping("/page")
    public String reviewPage(@RequestParam(name = "rentalId", required = false) Long rentalId,
                             Principal principal, Model model) {
        // 작성할 대여를 선택하지 않은 경우 내 대여 목록으로 돌아갑니다.
        if (rentalId == null) {
            return "redirect:/rental/borrower-list";
        }
        Optional<Long> existingReviewId = reviewService.findMyReviewId(rentalId, principal.getName());
        if (existingReviewId.isPresent()) {
            return "redirect:/reviews/" + existingReviewId.get();
        }

        // 작성 화면에서도 대여자, 반납 상태, 중복 여부를 검사합니다.
        model.addAttribute("itemTitle", reviewService.getReviewableItemTitle(rentalId, principal.getName()));
        model.addAttribute("rentalId", rentalId);
        return "review/review"; // templates/review/review.html 을 찾아감 (.html 제외)
    }

    // 새 후기와 이미 작성한 후기 모두 같은 상세 화면으로 이동합니다.
    @PostMapping
    public String createReview(@ModelAttribute ReviewCreateRequest request, Principal principal,
                               RedirectAttributes flash) {
        Long reviewId;
        try {
            reviewId = reviewService.createReview(principal.getName(), request);
        } catch (ResponseStatusException error) {
            if (error.getStatusCode() != HttpStatus.BAD_REQUEST || request.getRentalId() == null) {
                throw error;
            }
            flash.addAttribute("rentalId", request.getRentalId());
            flash.addFlashAttribute("error", error.getReason());
            flash.addFlashAttribute("content", request.getContent());
            flash.addFlashAttribute("rating", request.getRating());
            return "redirect:/reviews/page";
        } catch (DataIntegrityViolationException error) {
            // 동시 등록에서 DB 제약에 걸린 경우, 저장 트랜잭션이 끝난 뒤 기존 후기를 찾습니다.
            Optional<Long> existingReviewId = reviewService.findMyReviewId(request.getRentalId(), principal.getName());
            if (existingReviewId.isEmpty()) {
                throw error;
            }
            reviewId = existingReviewId.get();
        }
        return "redirect:/reviews/" + reviewId;
    }

    @GetMapping("/my")
    public String myReviews(@RequestParam(name = "page", defaultValue = "1") int page,
                            Principal principal, Model model) {
        model.addAttribute("myReviewList", true);
        return showReviewPage(reviewService.getMyReviews(principal.getName(), pageRequest(page, Sort.Direction.DESC)),
                "/reviews/my", model);
    }

    @GetMapping("/my/{id}")
    public String redirectOldReviewDetail(@PathVariable Long id) {
        return "redirect:/reviews/" + id;
    }

    @GetMapping("/{id}/edit")
    public String editPage(@PathVariable Long id, Principal principal, Model model) {
        ReviewResponse review = reviewService.getMyReview(id, principal.getName());
        model.addAttribute("reviewId", id);
        model.addAttribute("itemTitle", review.getItemTitle());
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
        return "redirect:/reviews/my";
    }

    // 전체 후기 목록과 단건 화면에서 같은 후기 카드를 사용합니다.
    @GetMapping
    public String allReviews(@RequestParam(name = "page", defaultValue = "1") int page, Model model) {
        return showReviewPage(reviewService.getAllReviews(pageRequest(page, Sort.Direction.ASC)), "/reviews", model);
    }

    @GetMapping("/{id}")
    public String reviewDetail(@PathVariable Long id, Model model) {
        ReviewResponse review = reviewService.getReview(id);
        model.addAttribute("detail", true);
        return showReviews(List.of(review), model);
    }

    @GetMapping("/items/{itemId}")
    public String reviewListByItem(@PathVariable Long itemId,
                                   @RequestParam(name = "page", defaultValue = "1") int page, Model model) {
        // 후기가 없는 물품도 이름을 표시할 수 있도록 물품을 직접 조회합니다.
        try {
            model.addAttribute("itemTitle", itemService.findById(itemId).getTitle());
        } catch (IllegalArgumentException error) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "물품을 찾을 수 없습니다.", error);
        }
        model.addAttribute("itemId", itemId);
        return showReviewPage(reviewService.getReviewsByItem(itemId, pageRequest(page, Sort.Direction.ASC)),
                "/reviews/items/" + itemId, model);
    }

    private PageRequest pageRequest(int page, Sort.Direction direction) {
        if (page < 1 || page > Integer.MAX_VALUE / PAGE_SIZE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "페이지 번호를 확인해 주세요.");
        }
        return PageRequest.of(page - 1, PAGE_SIZE, Sort.by(direction, "id"));
    }

    private String showReviewPage(Page<ReviewResponse> page, String path, Model model) {
        if (page.getNumber() > 0 && page.isEmpty()) {
            return "redirect:" + path + "?page=" + Math.max(1, page.getTotalPages());
        }
        model.addAttribute("reviewPage", page);
        model.addAttribute("reviewPagePath", path);
        return showReviews(page.getContent(), model);
    }

    private String showReviews(List<ReviewResponse> reviews, Model model) {
        model.addAttribute("reviews", reviews);
        return "review/reviewList";
    }
}
