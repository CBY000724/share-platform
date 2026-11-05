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
        return "rental/rentalList";
    }

    // 대여자의 대여 목록
//    @GetMapping("/rental-list")
//    public String rentalList(Model model){
//        model.addAttribute("rentalList",rentalService.getAllRentals());
//        return "rental/rentalList";
//    }

}
