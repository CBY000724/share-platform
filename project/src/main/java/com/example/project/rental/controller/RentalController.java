package com.example.project.rental.controller;

import com.example.project.rental.dto.RentalRequestDto;
import com.example.project.rental.service.RentalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@Controller
@RequestMapping("/rental")
public class RentalController {

    @Autowired
    private RentalService rentalService;

    // 대여 신청서
    @GetMapping("/rental-request/{itemId}")
    public String rentalRequestForm(@PathVariable Long itemId,Model model){
        model.addAttribute("itemId",itemId);
        return "rental/rentalRequest";
    }

    // 대여 신청(로그인 상태로 진입)
//    @PostMapping("/rental-request/{itemId}")
//    public String rentalRequest(
//            @PathVariable Long itemId,
//            @ModelAttribute RentalRequestDto request,
//            Principal principal){
//        request.setItemId(itemId);
//        rentalService.saveRentalRequest(request,principal.getName());
//        return "rental/rentalList";
//    }

    // 대여 신청(미로그인 상태로 진입)
    @PostMapping("/rental-request/{itemId}")
    public String rentalRequest(
            @PathVariable Long itemId,
            @ModelAttribute RentalRequestDto request){
        request.setItemId(itemId);
        rentalService.saveRentalRequest(request);
        return "redirect:/{memberId}/rental-list";
    }

    // NO TAP ver
    // 대여하는 회원의 대여 목록(내역)-신청목록/대여중목록
    @GetMapping("/{memberId}/rental-list")
    public String rentalList(@PathVariable Long memberId,Model model){
        // 승인 전 대여신청 목록
        model.addAttribute("requestList",rentalService.getAllRequestList(memberId));
        // 승인 후 대여신청 목록
        model.addAttribute("rentalList",rentalService.getAllRentalList(memberId));

        return "rental/rentalList";
    }

    // TAP ver
    // 대여하는 회원의 대여 목록(내역)-신청목록/대여중목록
    @GetMapping("/{memberId}/rental-list-tap")
    public String rentalListTap(@PathVariable Long memberId,Model model){
        // 승인 전 대여신청 목록
        model.addAttribute("requestList",rentalService.getAllRequestList(memberId));
        // 승인 후 대여신청 목록
        model.addAttribute("rentalList",rentalService.getAllRentalList(memberId));

        return "rental/rentalTapList";
    }

}
