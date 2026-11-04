package com.example.project.rental.dto;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class RentalBorrowerResponseDto {
    // (내가 다른 사람에게 신청한 대여 목록/물건을 대여하는 사람)
    // 대여 물건 목록,신청 상세 내용 >> 화면에 보여줄 데이터
    private Long rentalId;
    private Long itemId;

    private String lenderName; // member
    private String itemTitle; // item
    private LocalDateTime requestedAt;
    private LocalDateTime rentalStartDate;
    private LocalDateTime rentalEndDate;

    private String requestContent;
    private LocalDateTime updatedAt;

    private String rentalStatus;
    private LocalDateTime returnedAt;

}
