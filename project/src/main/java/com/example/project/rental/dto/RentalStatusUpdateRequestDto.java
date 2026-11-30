package com.example.project.rental.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RentalStatusUpdateRequestDto {
    // JSON에서 받은 값을 담는 곳
    private String status;

    // 화면이 전송한 JSON을 status에 저장(set)
//    public void setStatus(String status) {
//        this.status = status;
//    }
    // 컨트롤러가 status에 저장되어있는 값을 읽음(get)
//    public String getStatus() {
//        return status;
//    }
}
