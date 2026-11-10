package com.example.project.member.dto;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

// 마이페이지에 필요한 정보만 전달합니다. 회원 비밀번호 등은 포함하지 않습니다.
@Getter
@RequiredArgsConstructor
public class MemberReviewDto {
    private final Long reviewId;
    private final Long itemId;
    private final String itemTitle;
    private final String content;
    private final int rating;

}
