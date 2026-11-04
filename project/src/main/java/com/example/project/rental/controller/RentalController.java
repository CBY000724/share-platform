package com.example.project.rental.controller;

import com.example.project.rental.dto.RentalRequestDto;
import com.example.project.rental.service.RentalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/rental")
public class RentalController {

    @Autowired
    private RentalService rentalService;

    // 대여 신청서
    @GetMapping("/rental-request")
    public String rentalRequestForm(){
        return "rental/rentalRequest";
    }

    // 대여 신청
    @PostMapping("/rental-request")
    public String rentalRequest(@ModelAttribute RentalRequestDto request){
        rentalService.saveRentalRequest(request);
        return "redirect:/rental/rental-request";
    }

    // 대여 목록 (목록에 보여줄 정보: )
    @GetMapping("/rental-list")
    public String rentalList(Model model){
        model.addAttribute("rentalList",rentalService.getAllRentals());
        return "rental/rentalList";
    }

}
