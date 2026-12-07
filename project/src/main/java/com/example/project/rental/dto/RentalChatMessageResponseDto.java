package com.example.project.rental.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

// 말풍선 1개에 들어가는 데이터 응답 DTO
@Getter
@AllArgsConstructor
public class RentalChatMessageResponseDto {
    // 메시지 고유 번호
    private Long id;

    // 보낸 사람 이름 (예: "김민준")
    private String senderName;

    // 보낸 사람 역할 ("물품 소유자" 또는 "대여자")
    private String senderRole;

    // 내가 보낸 메시지인지 여부 (true면 오른쪽, false면 왼쪽 말풍선)
    private boolean mine;

    // 메시지 내용
    private String content;

    // 보낸 시각
    private LocalDateTime createdAt;
}
