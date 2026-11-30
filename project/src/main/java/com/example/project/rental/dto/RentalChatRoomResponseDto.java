package com.example.project.rental.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class RentalChatRoomResponseDto {
    // 대여 신청 고유 번호
    private Long rentalId;

    // 현재 대여 상태 ("승인", "대여중", "반납", "취소")
    private String rentalStatus;

    // 지금 메시지를 보낼 수 있는지 여부 ("승인", "대여중"이면 true / "반납", "취소"면 false)
    private boolean canSend;

    // 대화 상대방 이름 (대여자가 보면 소유자 이름, 소유자가 보면 대여자 이름)
    private String counterpartName;

    // 대화 상대방 역할 ("물품 소유자" 또는 "대여자")
    private String counterpartRole;

    // 메시지 목록 (처음 열면 전체 목록, 폴링 시에는 새로 추가된 메시지만 담김)
    private List<RentalChatMessageResponseDto> messages;
}
