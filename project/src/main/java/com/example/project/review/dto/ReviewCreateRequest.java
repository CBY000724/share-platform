package com.example.project.review.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class ReviewCreateRequest {
    private Long itemId;
    private Long rentalId;
    private String content;
    private int rating;
}
