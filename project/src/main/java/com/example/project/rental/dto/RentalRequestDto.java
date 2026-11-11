package com.example.project.rental.dto;

import com.example.project.rental.entity.RentalEntity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter // 입력된 데이터 조회
@Setter // HTML에서 전달된 데이터를 DTO에 담음
@NoArgsConstructor // 매개변수가 없는 기본 생성자를 자동으로 만들어 줌
public class RentalRequestDto {
    // 사용자가 대여 신청서에 입력,수정하는 데이터
    private Long itemId; // item
    private Long rentalId;
    private String itemTitle;

    private LocalDateTime rentalStartDate;
    private LocalDateTime rentalEndDate;
    private String requestContent;
    // 대여 시작,종료,내용
    // DB에 저장할 데이터라면 Entity로 변환하는 과정이 필요

    //신청서 수정을 위한 생성자
    public RentalRequestDto(RentalEntity rental){
        this.itemId=rental.getItem().getId();
        this.itemTitle=rental.getItem().getTitle();
        this.rentalId=rental.getId();

        this.rentalStartDate=rental.getRentalStartDate();
        this.rentalEndDate=rental.getRentalEndDate();
        this.requestContent=rental.getRequestContent();
    }

}
