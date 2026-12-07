package com.example.project.rental.dto;

import lombok.Data;

// 브라우저가 메시지 전송(POST)할 때 JSON으로 보내는 요청 DTO
@Data
public class RentalChatMessageRequestDto {
    private String content;
}
