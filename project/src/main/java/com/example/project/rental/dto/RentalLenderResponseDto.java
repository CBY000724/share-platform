package com.example.project.rental.dto;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class RentalLenderResponseDto {
    // (내가 빌려준 물품에 들어온 대여 신청 목록 및 기록/물건의 소유자)
    // 대여 신청 목록,신청 상세 내용 >> 화면에 보여줄 데이터
    private Long rentalId;
    private Long itemId;

    private String borrowerName; // member
    private String itemTitle; // item
    private LocalDateTime requestedAt;
    private LocalDateTime rentalStartDate;
    private LocalDateTime rentalEndDate;

    private String requestContent;

    private String rentalStatus;
    private LocalDateTime returnedAt;

}
