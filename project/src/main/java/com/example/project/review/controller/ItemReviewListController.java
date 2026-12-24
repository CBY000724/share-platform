package com.example.project.review.controller;

import com.example.project.item.service.ItemService;
import com.example.project.review.dto.ReviewPeriod;
import com.example.project.review.dto.ReviewResponse;
import com.example.project.review.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class ItemReviewListController {
    private final ItemService items;
    private final ReviewService reviews;

    @GetMapping("/reviews/items/{itemId}")
    public String list(@PathVariable Long itemId, @RequestParam(defaultValue = "ALL") ReviewPeriod period,
                       @RequestParam(defaultValue = "1") int page, Model model, RedirectAttributes redirect) {
        model.addAttribute("itemTitle", itemTitle(itemId));
        Page<ReviewResponse> result = loadReviews(itemId, period, page);
        if (result.getNumber() > 0 && result.isEmpty()) {
            redirect.addAttribute("period", period.name());
            redirect.addAttribute("page", Math.max(1, result.getTotalPages()));
            return "redirect:/reviews/items/" + itemId;
        }
        addResults(model, itemId, period, result);
        return "review/reviewList";
    }

    @GetMapping(value = "/api/items/{itemId}/reviews", produces = MediaType.TEXT_HTML_VALUE)
    public String results(@PathVariable Long itemId, @RequestParam(defaultValue = "ALL") ReviewPeriod period,
                          @RequestParam(defaultValue = "1") int page, Model model) {
        itemTitle(itemId);
        Page<ReviewResponse> result = loadReviews(itemId, period, page);
        if (result.getNumber() > 0 && result.isEmpty()) {
            result = loadReviews(itemId, period, Math.max(1, result.getTotalPages()));
        }
        addResults(model, itemId, period, result);
        return "review/reviewList :: results";
    }

    private String itemTitle(Long itemId) {
        try {
            return items.findById(itemId).getTitle();
        } catch (IllegalArgumentException error) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "물품을 찾을 수 없습니다.", error);
        }
    }

    private Page<ReviewResponse> loadReviews(Long itemId, ReviewPeriod period, int page) {
        return reviews.getReviewsByItem(itemId, period, ReviewViewController.pageRequest(page, Sort.Direction.ASC));
    }

    private void addResults(Model model, Long itemId, ReviewPeriod period, Page<ReviewResponse> result) {
        model.addAttribute("itemId", itemId);
        model.addAttribute("reviewPeriod", period);
        model.addAttribute("reviewPage", result);
        model.addAttribute("reviews", result.getContent());
    }
}
