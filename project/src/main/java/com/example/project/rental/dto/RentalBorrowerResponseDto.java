package com.example.project.rental.dto;

import com.example.project.rental.entity.RentalEntity;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class RentalBorrowerResponseDto {
    // (내가 다른 사람에게 신청한 대여 목록/물건을 대여하는 사람)
    // 대여 물건 목록,신청 상세 내용 >> 화면에 보여줄 데이터
    private Long rentalId;
    private Long itemId;
    private Long memberId;

    private String lenderUsername; // member
    private String lenderName; // member
    private String itemTitle; // item
    private LocalDateTime requestedAt;
    private LocalDateTime rentalStartDate;
    private LocalDateTime rentalEndDate;

    private String requestContent;
    private LocalDateTime updatedAt;

    private String rentalStatus;
    private LocalDateTime returnedAt;

    // Entity 데이터를 DTO로 변환하는 생성자
    public RentalBorrowerResponseDto(RentalEntity rental){
        this.rentalId=rental.getId();
        this.itemId=rental.getItem().getId();
        this.memberId=rental.getMember().getId();

        this.lenderUsername=rental.getItem().getMember().getName();
        this.lenderUsername=rental.getItem().getMember().getUsername();
        this.itemTitle=rental.getItem().getTitle();
        this.requestedAt=rental.getRequestedAt();
        this.rentalStartDate=rental.getRentalStartDate();
        this.rentalEndDate=rental.getRentalEndDate();

        this.requestContent=rental.getRequestContent();
        this.updatedAt=rental.getUpdatedAt();

        this.rentalStatus=rental.getRentalStatus();
        this.returnedAt=rental.getReturnedAt();
    }

}
