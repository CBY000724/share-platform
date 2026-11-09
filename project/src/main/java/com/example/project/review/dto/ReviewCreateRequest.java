package com.example.project.review.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// 폼 요청의 @ModelAttribute가 setter를 통해 입력값을 채웁니다.
@Getter
@Setter
@NoArgsConstructor
public class ReviewCreateRequest {
    // 물품은 서버가 이 대여 ID로 조회한 대여 내역에서 가져옵니다.
    private Long rentalId;
    private String content;
    private int rating;
}
