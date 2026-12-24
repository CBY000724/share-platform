package com.example.project.rental.controller;

import com.example.project.rental.dto.RentalStatusUpdateRequestDto;
import com.example.project.rental.service.RentalStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;

// REST API: 화면과 서버가 서로 부탁하고 대답할 때 사용하는 정돈된 약속/JSON 데이터를 만들어줌
@RestController
@RequestMapping("/api/rental")
@RequiredArgsConstructor
public class RentalApiController {
    private final RentalStatusService rentalStatusService;

    // 대여 상태를 승인으로 바꿔줌
    // PATCH: 기존 내용 중 일부만 바꿈
    /*
     * 삭제한 수동 대여 시작 분기
     * } else if ("대여중".equals(request.getStatus())) {
     *     rentalStatusService.startRental(rentalId, principal.getName());
     *     return "대여를 시작했습니다.";
     * }
     * 이전에는 소유자가 이 API에 대여중을 보내면 결제 확인 없이 대여를 시작할 수 있었습니다.
     * 이제 결제 서비스가 PG 승인 결과를 확인한 뒤에만 대여중으로 변경합니다.
     * 화면의 버튼과 API 분기를 함께 제거해 이전 요청으로도 결제 단계를 건너뛸 수 없게 했습니다.
     */
    @PatchMapping("/{rentalId}/status")
    public String updateStatus(
            @PathVariable Long rentalId,
            @RequestBody RentalStatusUpdateRequestDto request,
            Principal principal){

        if ("승인".equals(request.getStatus())){
            rentalStatusService.approveRental(rentalId,principal.getName());

            return "대여 신청을 승인했습니다.";

        } else if ("대여불가".equals(request.getStatus())){
            rentalStatusService.rejectRental(rentalId,principal.getName());

            return "대여 신청을 대여불가 처리했습니다.";

        } else if ("반납".equals(request.getStatus())) {
            rentalStatusService.returnRental(rentalId, principal.getName());

            return "반납 완료했습니다.";
        }

        // 이전 코드: return "처리할 수 없는 상태입니다.";
        // 문자열을 그대로 반환하면 HTTP 200이므로, 지원하지 않는 상태 요청은 HTTP 400으로 응답합니다.
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "처리할 수 없는 상태입니다.");
    }

    // 상태나 기간 검증 실패 사유를 HTTP 400과 함께 보내 소유자 화면에서 안내할 수 있게 합니다.
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> invalidStatusChange(IllegalArgumentException error) {
        return ResponseEntity.badRequest().body(error.getMessage());
    }
}
