package com.example.project.rental.controller;

import com.example.project.item.entity.ItemEntity;
import com.example.project.item.service.ItemService;
import com.example.project.rental.dto.RentalRequestDto;
import com.example.project.rental.service.RentalRequestService;
import com.example.project.rental.service.RentalSelectService;
import com.example.project.rental.service.RentalStatusService;
import com.example.project.review.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@Controller
// 의존성 주입 방식 통일화 Autowired -> RequiredArgsConstructor (생성자를 통해 주입)
@RequiredArgsConstructor
@RequestMapping("/rental")
public class RentalController {

    // RentalService 기능별로 분리
    private final RentalRequestService rentalRequestService;
    private final RentalSelectService rentalSelectService;
    private final RentalStatusService rentalStatusService;
    private final ItemService itemService;
    private final ReviewService reviewService;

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

        rentalRequestService.saveRentalRequest(request,principal.getName());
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
        RentalRequestDto request=rentalRequestService.requestEditForm(rentalId,principal.getName());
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

        rentalRequestService.updateRequestEdit(rentalId,request,principal.getName());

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
        model.addAttribute("requestList",rentalSelectService.getAllRequestList(username));
        // 승인 후 대여신청 목록
        model.addAttribute("rentalList",rentalSelectService.getAllRentalList(username));

        return "rental/rentalList";
    }
    // TAP ver
    // 대여하는 회원의 대여 목록(내역)
    @GetMapping("/borrower-list-tap")
    public String rentalListTap(Principal principal,Model model){

        // 로그인한 사용자 정보 가져오기
        String username=principal.getName();

        // 승인 전 대여신청 목록
        model.addAttribute("requestList",rentalSelectService.getAllRequestList(username));
        // 승인 후 대여신청 목록
        model.addAttribute("rentalList",rentalSelectService.getAllRentalList(username));

        return "rental/rentalListTap";
    }

    // SELECT(대여하는 회원)
    // 대여하는 회원의 대여 신청 상세페이지(상세 내역)
    @GetMapping("/borrower-list/detail")
    public String borrowerDetail(
            @RequestParam Long rentalId,
            Principal principal,
            Model model){
        // 로그인한 사용자 정보 가져오기
        String username=principal.getName();

        // 신청서 하나의 상세페이지 (있으면 보여주기)
        rentalSelectService.borrowerRequestSelectOne(rentalId,username)
                .ifPresent(requestDetail -> {
                    model.addAttribute("detail", requestDetail);
                    if ("반납".equals(requestDetail.getRentalStatus())) {
                        reviewService.findMyReviewId(rentalId, username)
                                .ifPresent(id -> model.addAttribute("existingReviewId", id));
                    }
                });

        return "rental/borrowerRequestDetail";
    }

    // DELETE
    // 대여 신청 삭제 (대기 상태)
    @PostMapping("/borrower-list/delete")
    public String delete(
            @RequestParam Long rentalId,
            Principal principal) {

        rentalRequestService.deleteRequest(
                rentalId,
                principal.getName()
        );

        return "redirect:/rental/borrower-list";
    }

    // UPDATE
    // 대여 신청 취소 (승인,대여시작 상태)
    @PostMapping("/borrower-list/cancel")
    public String cancel(
            @RequestParam Long rentalId,
            Principal principal) {

        rentalRequestService.cancelRequest(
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
        model.addAttribute("lenderRequestList",rentalSelectService.getAllLenderRequestList(username));
        // 승인 후 대여신청 목록
        model.addAttribute("lenderRentalList",rentalSelectService.getAllLenderRentalList(username));

        return "rental/lenderList";
    }

    // SELECT(물건을 소유한 회원)
    // 물건을 소유한 회원의 대여 신청 상세페이지(상세 내역)
    @GetMapping("/lender-list/detail")
    public String lenderDetail(
            @RequestParam Long rentalId,
            Principal principal,
            Model model){
        // 로그인한 사용자 정보 가져오기
        String username=principal.getName();

        // 신청서 하나의 상세페이지 (있으면 보여주기)
        rentalSelectService.lenderRequestSelectOne(rentalId,username)
                .ifPresent(requestDetail->{ model.addAttribute("detail",requestDetail);});

          return "rental/lenderRequestDetail";
    }

    // UPDATE(물건을 소유한 회원)-대기 상태의 신청
    // 승인
    // 물건을 소유한 회원이 대여하는 회원의 대여 상태를 변경해 줌
    @PostMapping("/lender-pending/approve")
    public String approve(
            @RequestParam Long rentalId,
            Principal principal){

        // 승인할 대여 신청 건 번호 전달/현재 로그인한 회원 ID 전달
        rentalStatusService.approveRental(rentalId,principal.getName());

        return "redirect:/rental/lender-list";
    }
    // UPDATE(물건을 소유한 회원)-대기 상태의 신청
    // 대여불가
    // 물건을 소유한 회원이 대여하는 회원의 대여 상태를 변경해 줌
    @PostMapping("/lender-pending/reject")
    public String reject(
            @RequestParam Long rentalId,
            Principal principal){

        // 승인할 대여 신청 건 번호 전달/현재 로그인한 회원 ID 전달
        rentalStatusService.rejectRental(rentalId,principal.getName());

        return "redirect:/rental/lender-list";
    }
    // UPDATE(물건을 소유한 회원)-승인 상태의 신청
    // 대여시작
    // 물건을 소유한 회원이 대여하는 회원의 대여 상태를 변경해 줌
    @PostMapping("/lender-pending/approved/start-rental")
    public String startRental(
            @RequestParam Long rentalId,
            Principal principal){

        // 승인할 대여 신청 건 번호 전달/현재 로그인한 회원 ID 전달
        rentalStatusService.startRental(rentalId,principal.getName());

        return "redirect:/rental/lender-list";
    }
    // UPDATE(물건을 소유한 회원)-승인 상태의 신청
    // 대여시작
    // 물건을 소유한 회원이 대여하는 회원의 대여 상태를 변경해 줌
    @PostMapping("/lender-pending/approved/renting")
    public String renting(
            @RequestParam Long rentalId,
            Principal principal){

        // 승인할 대여 신청 건 번호 전달/현재 로그인한 회원 ID 전달
        rentalStatusService.renting(rentalId,principal.getName());

        return "redirect:/rental/lender-list";
    }
    // UPDATE(물건을 소유한 회원)-승인 상태의 신청
    // 물건을 소유한 회원이 대여하는 회원의 대여 상태를 변경해 줌
    @PostMapping("/lender-pending/approved/return-rental")
    public String returnRental(
            @RequestParam Long rentalId,
            Principal principal){

        // 승인할 대여 신청 건 번호 전달/현재 로그인한 회원 ID 전달
        rentalStatusService.returnRental(rentalId,principal.getName());

        return "redirect:/rental/lender-list";
    }
}
