package com.example.project.rental.service;

import com.example.project.rental.dto.RentalChatMessageResponseDto;
import com.example.project.rental.dto.RentalChatRoomResponseDto;
import org.springframework.stereotype.Service;

@Service
public class RentalChatService {
    /*
     * RentalChatMessageRequestDto >> 요청: 메세지 전송용
     * RentalChatMessageResponseDto >> 응답: 말풍선 1개
     * RentalChatRoomResponseDto >> 응답: 채팅방 상태 + 말풍선 목록
     */
    public RentalChatRoomResponseDto getMessage(Long rentalId, String name, Long afterId) {
        return null;
    }

    public RentalChatMessageResponseDto sendMessage(Long rentalId, String name, String content) {
        return null;
    }
}
