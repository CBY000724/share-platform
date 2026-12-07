package com.example.project.rental.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

// 채팅방 전체 응답 DTO (채팅방 상태 + 메시지 목록)
@Getter
@AllArgsConstructor
public class RentalChatRoomResponseDto {
    // 대여 신청 고유 번호
    private Long rentalId;

    // 현재 대여 상태 ("승인", "대여중", "반납", "취소")
    private String rentalStatus;

    // 지금 메시지 전송 가능 여부 ("승인", "대여중"만 true / "반납", "취소"는 false)
    private boolean canSend;

    // 대화 상대방 이름 (소유자면 대여자 이름, 대여자면 소유자 이름)
    private String counterpartName;

    // 대화 상대방 역할 ("물품 소유자" 또는 "대여자")
    private String counterpartRole;

    // 해당 대여 건의 전체 메시지 목록 (오래된 순)
    private List<RentalChatMessageResponseDto> messages;
}
