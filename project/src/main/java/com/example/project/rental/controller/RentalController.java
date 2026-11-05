package com.example.project.rental.controller;

import com.example.project.item.entity.ItemEntity;
import com.example.project.item.service.ItemService;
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
    @Autowired
    private ItemService itemService;
    // INSERT FORM
    // 대여 신청서
    @GetMapping("/request/{itemId}")
    public String rentalRequestForm(
            @PathVariable Long itemId,
            Model model){

        model.addAttribute("itemId",itemId);

        ItemEntity item = itemService.findById(itemId);
        model.addAttribute("itemTitle", item.getTitle());

        return "rental/rentalRequest";
    }

    // INSERT
    // 대여 신청 저장(로그인 상태로 진입)
    @PostMapping("/request/{itemId}")
    public String rentalRequest(
            @PathVariable Long itemId,
            @ModelAttribute RentalRequestDto request,
            Principal principal){

        request.setItemId(itemId);

        rentalService.saveRentalRequest(request,principal.getName());
        return "redirect:/rental/borrower-list";
    }

    // UPDATE FORM
    // 대여 신청서 수정
    @GetMapping("/request-edit/{rentalId}")
    public String requestEditForm(
            @PathVariable Long rentalId,
            Principal principal,
            Model model){

        // 기존 대여 신청 정보 조회
        RentalRequestDto request=rentalService.requestEditForm(rentalId,principal.getName());
        // HTML에 전달
        model.addAttribute("request",request);
        return "rental/requestEdit";
    }

    // UPDATE
    // 대여 신청서 수정
    @PostMapping("/request-edit/{rentalId}")
    public String requestEdit(
            @PathVariable Long rentalId,
            @ModelAttribute RentalRequestDto request,
            Principal principal){

        rentalService.updateRequestEdit(rentalId,request,principal.getName());

        return "redirect:/rental/borrower-list";
    }

    // SELECT(대여하는 회원)
    // NO TAP ver
    // 대여하는 회원의 대여 목록(내역)-신청목록/대여중목록
    @GetMapping("/borrower-list")
    public String rentalList(Principal principal,Model model){

        // 로그인한 사용자 정보 가져오기
        String username=principal.getName();

        model.addAttribute("username",username);

        // 승인 전 대여신청 목록
        model.addAttribute("requestList",rentalService.getAllRequestList(username));
        // 승인 후 대여신청 목록
        model.addAttribute("rentalList",rentalService.getAllRentalList(username));

        return "rental/rentalList";
    }
    // TAP ver
    // 대여하는 회원의 대여 목록(내역)
    @GetMapping("/borrower-list-tap")
    public String rentalListTap(Principal principal,Model model){

        // 로그인한 사용자 정보 가져오기
        String username=principal.getName();

        // 승인 전 대여신청 목록
        model.addAttribute("requestList",rentalService.getAllRequestList(username));
        // 승인 후 대여신청 목록
        model.addAttribute("rentalList",rentalService.getAllRentalList(username));

        return "rental/rentalListTap";
    }

    // DELETE
    // 대여 신청 취소 (대기 상태)
    @PostMapping("/pending/cancel")
    public String cancel(
            @RequestParam Long rentalId,
            Principal principal) {

        rentalService.cancelRequest(
                rentalId,
                principal.getName()
        );

        return "redirect:/rental/borrower-list";
    }

    // SELECT(물건을 소유한 회원)
    // NO TAP ver
    // 물건을 소유한 회원의 대여 신청 목록(내역)
    @GetMapping("/lender-list")
    public String lenderList(Principal principal,Model model){

        // 로그인한 사용자 정보 가져오기
        String username=principal.getName();

        // 승인 전 대여신청 목록
        model.addAttribute("lenderRequestList",rentalService.getAllLenderRequestList(username));
        // 승인 후 대여신청 목록
        model.addAttribute("lenderRentalList",rentalService.getAllLenderRentalList(username));

        return "rental/lenderList";
    }

    // UPDATE(물건을 소유한 회원)-대기 상태의 신청
    // 물건을 소유한 회원이 대여하는 회원의 대여 상태를 변경해 줌
    @PostMapping("/pending/approve")
    public String approve(
            @RequestParam Long rentalId,
            Principal principal){

        // 승인할 대여 신청 건 번호 전달/현재 로그인한 회원 ID 전달
        rentalService.approveRental(rentalId,principal.getName());

        return "redirect:/rental/lender-list";
    }
    @PostMapping("/pending/reject")
    public String reject(
            @RequestParam Long rentalId,
            Principal principal){

        // 승인할 대여 신청 건 번호 전달/현재 로그인한 회원 ID 전달
        rentalService.rejectRental(rentalId,principal.getName());

        return "redirect:/rental/lender-list";
    }

    // UPDATE(물건을 소유한 회원)-승인 상태의 신청
    // 물건을 소유한 회원이 대여하는 회원의 대여 상태를 변경해 줌
    @PostMapping("/approved/start-rental")
    public String startRental(
            @RequestParam Long rentalId,
            Principal principal){

        // 승인할 대여 신청 건 번호 전달/현재 로그인한 회원 ID 전달
        rentalService.startRental(rentalId,principal.getName());

        return "redirect:/rental/lender-list";
    }
    @PostMapping("/approved/return-rental")
    public String returnRental(
            @RequestParam Long rentalId,
            Principal principal){

        // 승인할 대여 신청 건 번호 전달/현재 로그인한 회원 ID 전달
        rentalService.returnRental(rentalId,principal.getName());

        return "redirect:/rental/lender-list";
    }



}
