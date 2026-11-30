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

    // 1. 메세지 조회 API
    // 주소 예시: GET /api/rental/5/chat/messages?afterId=12
    @GetMapping("/messages")
    public RentalChatRoomResponseDto getMessage(
            @PathVariable Long rentalId,
            @RequestParam(required = false) Long afterId,
            Principal principal) {
        // Service에 조회를 맡기고 받은 응답 DTO를 JSON으로 반환
        return rentalChatService.getMessage(rentalId,principal.getName(),afterId);
    }

    // 2. 메세지 전송(저장) API
    // 주소 예시: POST /api/rental/5/chat/messages
    @PostMapping("/messages")
    public ResponseEntity<RentalChatMessageResponseDto> sendMessage(
            @PathVariable Long rentalId,
            @RequestBody RentalChatMessageRequestDto chatRequestDto,
            Principal principal) {

        // 삼항연산자로 처리: request가 비어있어도 에러가 나지않게 안전하게 내용만 꺼냄
        String content = (chatRequestDto !=null) ? chatRequestDto.getContent() : null;

        // Service에서 전송한 메세지 검사(권한/상태/글자 수 등)후 DB에 저장하고 저장된 메세지 DTO를 돌려받아 저장(전송)
        RentalChatMessageResponseDto saved = rentalChatService.sendMessage(rentalId,principal.getName(),content);

        // "새 리소스 생성 성공"을 뜻하는 HTTP 201(Created) 상태 코드와 함께 저장된 메시지를 JSON으로 반환
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // 3. 이 Controller 전용 공통 예외 처리기 (getMessages, sendMessage 마다 try-catch를 반복하지 않기 위해 사용)
    @ExceptionHandler(ResponseStatusException.class)
    //
    public ResponseEntity<Map<String,String>> handleError(ResponseStatusException error) {
        // 1. Service에서 던진 오류 사유를 꺼냄 (ex."반납이 완료디어 채팅을 보낼 수 없습니다.")
        String message = error.getReason();

        // 2. 혹시 오류 사유가 비어 있으면 기본 안내 문구를 넣음
        if (message == null) {
            message = "채팅 요청을 처리할 수 없습니다.";
        }

        // 3. 브라우저 JS로 보낼 JSON 데이터({ "message": "오류 내용" })를 만듦
        Map<String, String> body = new HashMap<>();
        body.put("message", message);

        // 4. Service가 정한 상태 코드(400, 403, 409 등)와 함께 JSON 응답 반환
        return ResponseEntity.status(error.getStatusCode()).body(body);
    }
}
