package com.example.project.rental.controller;

import com.example.project.rental.dto.RentalChatMessageRequestDto;
import com.example.project.rental.dto.RentalChatMessageResponseDto;
import com.example.project.rental.dto.RentalChatRoomResponseDto;
import com.example.project.rental.service.RentalChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/rental/{rentalId}/chat")
@RequiredArgsConstructor
public class RentalChatApiController {
    private final RentalChatService rentalChatService;

    // 1. 채팅 메시지 전체 조회 API
    // 주소 예시: GET /api/rental/5/chat/messages
    @GetMapping("/messages")
    public RentalChatRoomResponseDto getMessages(
            @PathVariable Long rentalId,
            Principal principal) {
        // 해당 대여 건의 채팅방 상태 + 전체 메시지 목록을 JSON으로 반환
        return rentalChatService.getMessages(rentalId, principal.getName());
    }

    // 2. 채팅 메시지 전송(저장) API
    // 주소 예시: POST /api/rental/5/chat/messages
    @PostMapping("/messages")
    public ResponseEntity<RentalChatMessageResponseDto> sendMessage(
            @PathVariable Long rentalId,
            @RequestBody(required = false) RentalChatMessageRequestDto chatRequestDto,
            Principal principal) {

        // 요청 본문이 비어있어도 NullPointerException 안 나게 안전하게 꺼냄
        String content = (chatRequestDto != null) ? chatRequestDto.getContent() : null;

        // 권한·상태·글자 수 검사 후 DB 저장
        RentalChatMessageResponseDto saved = rentalChatService.sendMessage(rentalId, principal.getName(), content);

        // HTTP 201(Created) 상태 코드와 저장된 메시지 JSON 반환
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // 3. 이 컨트롤러 전용 예외 처리기 (Service에서 던진 ResponseStatusException을 JSON 오류로 변환)
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> handleError(ResponseStatusException error) {
        String message = error.getReason();
        if (message == null) {
            message = "채팅 요청을 처리할 수 없습니다.";
        }

        // JS가 읽기 쉽게 { "message": "오류 사유" } JSON 형태로 반환
        Map<String, String> body = new HashMap<>();
        body.put("message", message);

        return ResponseEntity.status(error.getStatusCode()).body(body);
    }
}
