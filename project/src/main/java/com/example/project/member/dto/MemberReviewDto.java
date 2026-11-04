package com.example.project.member.dto;

import lombok.Getter;

// 마이페이지에 필요한 정보만 전달합니다. 회원 비밀번호 등은 포함하지 않습니다.
@Getter
public class MemberReviewDto {
    private final Long itemId;
    private final String itemTitle;
    private final String content;
    private final int rating;

    public MemberReviewDto(Long itemId, String itemTitle, String content, int rating) {
        this.itemId = itemId;
        this.itemTitle = itemTitle;
        this.content = content;
        this.rating = rating;
    }
}
