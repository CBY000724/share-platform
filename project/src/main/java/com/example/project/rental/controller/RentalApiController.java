package com.example.project.rental.controller;

import com.example.project.rental.dto.RentalStatusUpdateRequest;
import com.example.project.rental.service.RentalStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

// REST API: 화면과 서버가 서로 부탁하고 대답할 때 사용하는 정돈된 약속/JSON 데이터를 만들어줌
@RestController
@RequestMapping("/api/rental")
@RequiredArgsConstructor
public class RentalApiController {
    private final RentalStatusService rentalStatusService;

    // 대여 상태를 승인으로 바꿔줌
    // PATCH: 기존 내용 중 일부만 바꿈
    @PatchMapping("/{rentalId}/status")
    public String updateStatus(
            @PathVariable Long rentalId,
            @RequestBody RentalStatusUpdateRequest request,
            Principal principal){

        if ("승인".equals(request.getStatus())){
            rentalStatusService.approveRental(rentalId,principal.getName());

            return "대여 신청을 승인했습니다.";

        } else if ("대여불가".equals(request.getStatus())){
            rentalStatusService.rejectRental(rentalId,principal.getName());

            return "대여 신청을 대여불가 처리했습니다.";

        } else if ("대여중".equals(request.getStatus())) {
            rentalStatusService.startRental(rentalId, principal.getName());

            return "대여를 시작했습니다.";

        } else if ("반납".equals(request.getStatus())) {
            rentalStatusService.returnRental(rentalId, principal.getName());

            return "반납 완료했습니다.";
        }

        return "처리할 수 없는 상태입니다.";
    }
}
