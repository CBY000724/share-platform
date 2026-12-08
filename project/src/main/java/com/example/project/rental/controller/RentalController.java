package com.example.project.rental.controller;

import com.example.project.item.entity.ItemEntity;
import com.example.project.item.service.ItemService;
import com.example.project.member.entity.MemberEntity;
import com.example.project.member.service.MemberService;
import com.example.project.payment.service.RentalPaymentService;
import com.example.project.rental.dto.RentalRequestDto;
import com.example.project.rental.service.*;
import com.example.project.review.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalDateTime;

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
    private final MemberService memberService;
    // 대여 상세 화면에 표시할 확정 금액과 결제 진행 여부를 결제 서비스에서 읽습니다.
    private final RentalPaymentService rentalPaymentService;

    // 대여 화면의 공통 헤더(header.css)에 로그인한 회원 정보를 전달
    @ModelAttribute
    public void addHeaderMember(Principal principal,Model model){
        MemberEntity member= memberService.findByUsername(principal.getName());
        model.addAttribute("headerMember",member);
    }

    // INSERT FORM
    // 대여 신청서
    @GetMapping("/request/{itemId}")
    public String rentalRequestForm(
            @PathVariable Long itemId,
            Model model){

        ItemEntity item = itemService.findById(itemId);
        model.addAttribute("itemId",itemId);
        model.addAttribute("itemTitle", item.getTitle());
        model.addAttribute("availabilityItem", item);
        // 기존 대여중인 신청서와 중복을 막음
        model.addAttribute("reversedPeriods",rentalSelectService.reversedPeriods(itemId));

        return "rental/borrowerRequest";
    }

    // INSERT
    // 대여 신청 저장(로그인 상태로 진입)
    @PostMapping("/request/{itemId}")
    public String rentalRequest(
            @PathVariable Long itemId,
            @ModelAttribute RentalRequestDto request,
            Principal principal,
            Model model){
        // 오류 메세지를 화면에 전달하기 위해 Model model 에 담음

        request.setItemId(itemId);

        // 날짜 검증 try/catch
        try {
            rentalRequestService.saveRentalRequest(request,principal.getName());

            return "redirect:/rental/borrower-list";
        } catch (IllegalArgumentException e) {
            // 신청서를 작성하기 위해 필요한 데이터들을 넘겨줌
            ItemEntity item = itemService.findById(itemId);
            model.addAttribute("itemId",itemId);
            model.addAttribute("itemTitle",item.getTitle());
            model.addAttribute("availabilityItem", item);
            // 기존 대여중인 신청서와 중복을 막음
            model.addAttribute("reversedPeriods",rentalSelectService.reversedPeriods(itemId));
            // 보여줄 오류 메세지/각 검증로직의 오류에 대한 메세지가 나옴
            model.addAttribute("errorMessage",e.getMessage());
            // 날짜가 비어있는 오류를 발견하면 다시 신청폼으로 넘겨줌
            return "rental/borrowerRequest";
        }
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
        model.addAttribute("availabilityItem", itemService.findById(request.getItemId()));
        // 기존 대여중인 신청서와 중복을 막음
        model.addAttribute("reversedPeriods",
                rentalSelectService.reversedPeriods(request.getItemId())
        );

        return "rental/borrowerRequestEdit";
    }

    // UPDATE
    // 대여 신청서 수정
    // 대여 신청서 수정 완료 -> 대여 신청 목록 >> 지금은 이 상태
    // 대여 신청서 수정 완료 -> 신청서 상세페이지
    @PostMapping("/request-edit/{rentalId}")
    public String requestEdit(
            @PathVariable Long rentalId,
            @ModelAttribute RentalRequestDto request,
            Principal principal,
            Model model){

        try {
            rentalRequestService.updateRequestEdit(rentalId, request, principal.getName());

            return "redirect:/rental/borrower-list";
        } catch (IllegalArgumentException e) {
            // 상태 검증 try/catch
            if ("대기 중인 신청만 수정/취소할 수 있습니다.".equals(e.getMessage())){
                String username = principal.getName();
                // return값이 borrowerList 화면을 반환하기 때문에 전달할 데이터를 다시 불러옴
                model.addAttribute("username",username);
                model.addAttribute("rentalList",rentalSelectService.getAllRentalList(username,null,null, null));
                model.addAttribute("totalRentalCount", rentalSelectService.getBorrowerTotalCount(username));
                model.addAttribute("selectedStatus",null);
                // 대여 상태 관련 로직 오류 팝업
                model.addAttribute("errorMessage",e.getMessage());

                return "rental/borrowerList";
            } else {
                // 날짜 검증 try/catch
                // DB에 저장된 기존 신청 내용을 다시 조회
                RentalRequestDto savedRequest = rentalRequestService.requestEditForm(rentalId,principal.getName());
                // 검증 실패 시 오류메세지를 전달하고 기존 내용이 담긴 수정폼을 보여줌
                model.addAttribute("request",savedRequest);
                model.addAttribute("availabilityItem", itemService.findById(savedRequest.getItemId()));
                // 기존 대여중인 신청서와 중복을 막음
                model.addAttribute("reversedPeriods",
                        rentalSelectService.reversedPeriods(savedRequest.getItemId())
                );
                // 날짜관련 검증 로직 오류 팝업
                model.addAttribute("errorMessage",e.getMessage());

                return "rental/borrowerRequestEdit";
            }
        }
    }

    // SELECT(대여하는 회원)
    // 대여하는 회원의 대여 목록(내역)-전체/상태별
    @GetMapping("/borrower-list")
    public String rentalList(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            @RequestParam(required = false) String period,
            Principal principal, Model model){

        // 로그인한 사용자 정보 가져오기
        String username=principal.getName();

        model.addAttribute("username",username);

        // 전체/상태별 대여 신청 목록
        model.addAttribute("rentalList",rentalSelectService.getAllRentalList(username, status, startDate, endDate));
        model.addAttribute("totalRentalCount", rentalSelectService.getBorrowerTotalCount(username));
        // 현재 선택된 상태/날짜
        model.addAttribute("selectedStatus",status);
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        // 선택된 버튼
        model.addAttribute("selectedPeriod",period);

        return "rental/borrowerList";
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
                    // 이전에는 신청 정보만 전달했습니다. 본인 신청 확인을 마친 뒤 결제 요약도 함께 전달합니다.
                    // 화면은 요약의 상태를 보고 결제하기, 결제 확인, 완료 금액 중 해당하는 내용을 표시합니다.
                    model.addAttribute("payment", rentalPaymentService.summary(rentalId));
                    // 반납 상태이면 리뷰 조회를 진행
                    if ("반납".equals(requestDetail.getRentalStatus())) {
                        reviewService.findMyReviewId(rentalId, username)
                                .ifPresent(id -> model.addAttribute("existingReviewId", id));
                    }
                });

        return "rental/borrowerDetail";
    }

    // DELETE
    // 대여 신청 삭제 (대기 상태)
    @PostMapping("/borrower-list/delete")
    public String delete(
            @RequestParam Long rentalId,
            Principal principal) {

        rentalRequestService.deleteRequest(
                rentalId, principal.getName()
        );

        return "redirect:/rental/borrower-list";
    }

    // UPDATE
    // 승인된 신청의 취소 요청. 결제 결과를 기다리는 중이면 상세 화면에서 이유를 안내합니다.
    @PostMapping("/borrower-list/cancel")
    public String cancel(
            @RequestParam Long rentalId,
            @RequestParam(defaultValue = "false") boolean stayOnDetail,
            Principal principal, RedirectAttributes flash) {
        // 이전에는 rentalRequestService.cancelRequest(rentalId, principal.getName()); 호출 결과가 실패하면 예외가 화면까지 전파됐습니다.
        // 이제 실패 사유를 한 번만 전달하는 플래시 메시지에 담고, 해당 신청 상세로 돌아갑니다.
        try {
            rentalRequestService.cancelRequest(rentalId, principal.getName());
        } catch (IllegalArgumentException error) {
            flash.addFlashAttribute("paymentError", error.getMessage());
            flash.addAttribute("rentalId", rentalId);
            return "redirect:/rental/borrower-list/detail";
        }

        // 승인상태의 상세화면에서 대여취소 버튼을 누르면 상세화면에 머무름
        if(stayOnDetail) {
            return "redirect:/rental/borrower-list/detail?rentalId=" + rentalId;
        }

        return "redirect:/rental/borrower-list";
    }

    // SELECT(물건을 소유한 회원)
    // 물건을 소유한 회원의 대여 신청 목록(내역)-전체/상태별
    @GetMapping("/lender-list")
    public String lenderList(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            @RequestParam(required = false) String period,
            Principal principal,Model model){

        // 로그인한 사용자 정보 가져오기
        String username=principal.getName();

        // 전체/상태별 대여 신청 목록
        model.addAttribute("lenderRentalList",rentalSelectService.getAllLenderRentalList(username,status,startDate,endDate));
        model.addAttribute("totalRentalCount", rentalSelectService.getLenderTotalCount(username));
        // 현재 선택된 상태/날짜
        model.addAttribute("selectedStatus",status);
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        // 선택된 버튼
        model.addAttribute("selectedPeriod",period);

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
                .ifPresent(requestDetail
                        ->model.addAttribute("detail",requestDetail));

          return "rental/lenderDetail";
    }

    // UPDATE(물건을 소유한 회원)-대기 상태의 신청
    // 승인
    // 물건을 소유한 회원이 대여하는 회원의 대여 상태를 변경해 줌
    @PostMapping("/lender-pending/approve")
    public String approve(
            @RequestParam Long rentalId,
            @RequestParam(defaultValue = "false") boolean stayOnDetail,
            Principal principal){

        // 승인할 대여 신청 건 번호 전달/현재 로그인한 회원 ID 전달
        rentalStatusService.approveRental(rentalId,principal.getName());

        // 상세화면에서 승인/대여불가/반납 버튼을 누르면 상세화면에 머무름
        if(stayOnDetail) {
            return "redirect:/rental/lender-list/detail?rentalId=" + rentalId;
        }

        return "redirect:/rental/lender-list";
    }
    // UPDATE(물건을 소유한 회원)-대기 상태의 신청
    // 대여불가
    // 물건을 소유한 회원이 대여하는 회원의 대여 상태를 변경해 줌
    @PostMapping("/lender-pending/reject")
    public String reject(
            @RequestParam Long rentalId,
            @RequestParam(defaultValue = "false") boolean stayOnDetail,
            Principal principal){

        // 승인할 대여 신청 건 번호 전달/현재 로그인한 회원 ID 전달
        rentalStatusService.rejectRental(rentalId,principal.getName());

        // 상세화면에서 승인/대여불가/반납 버튼을 누르면 상세화면에 머무름
        if(stayOnDetail) {
            return "redirect:/rental/lender-list/detail?rentalId=" + rentalId;
        }

        return "redirect:/rental/lender-list";
    }
    /*
     * 삭제한 수동 대여 시작 경로
     * @PostMapping("/lender-pending/approved/start-rental")
     * public String startRental(@RequestParam Long rentalId, Principal principal) {
     *     rentalStatusService.startRental(rentalId, principal.getName());
     *     return "redirect:/rental/lender-list";
     * }
     * 이 경로는 이전 대여 시작 폼을 처리했습니다. 결제 완료가 대여 시작 조건이 되면서
     * 폼과 경로를 함께 제거했습니다. 아래 반납 경로는 대여중 상태에서 계속 사용합니다.
     */
    // 반납
    @PostMapping("/lender-pending/approved/return-rental")
    public String returnRental(
            @RequestParam Long rentalId,
            @RequestParam(defaultValue = "false") boolean stayOnDetail,
            Principal principal){

        // 승인할 대여 신청 건 번호 전달/현재 로그인한 회원 ID 전달
        rentalStatusService.returnRental(rentalId,principal.getName());

        // 상세화면에서 승인/대여불가/반납 버튼을 누르면 상세화면에 머무름
        if(stayOnDetail) {
            return "redirect:/rental/lender-list/detail?rentalId=" + rentalId;
        }

        return "redirect:/rental/lender-list";
    }
}
