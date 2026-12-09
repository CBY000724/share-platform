package com.example.project.payment.controller;

// 주문 준비, 인증 정보 저장, PG 승인 확인을 처리하는 서비스입니다.
import com.example.project.payment.service.RentalPaymentService;
// final 필드를 받는 생성자를 Lombok이 만들어 스프링이 결제 서비스를 주입합니다.
import lombok.RequiredArgsConstructor;
// 결제 준비 요청에 HTTP 상태 코드와 JSON 본문을 함께 반환합니다.
import org.springframework.http.ResponseEntity;
// HTTP 요청을 처리하고 Thymeleaf 뷰 이름을 반환할 수 있는 컨트롤러입니다.
import org.springframework.stereotype.Controller;
// 결제 인증 콜백에서 받은 값을 확인 폼에 전달합니다.
import org.springframework.ui.Model;
// 요청 경로, HTTP 메서드, 경로 변수와 파라미터, JSON 응답을 지정하는 MVC 어노테이션입니다.
import org.springframework.web.bind.annotation.*;
// 서비스가 정한 응답 상태와 사용자 안내 문구를 받습니다.
import org.springframework.web.server.ResponseStatusException;
// 상세로 돌아갈 때 신청 번호와 한 번만 표시할 메시지를 전달합니다.
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Spring Security가 인증한 사용자의 로그인 아이디를 읽습니다.
import java.security.Principal;
// 오류 응답을 { "message": "안내 문구" } 형식으로 만듭니다.
import java.util.Map;

// 결제 관련 요청은 모두 대여 신청 ID를 기준으로 들어옵니다.
@Controller
@RequiredArgsConstructor
@RequestMapping("/rental/payments/{rentalId}")
public class RentalPaymentController {
    private final RentalPaymentService payments;

    // 사용자가 주의사항 팝업에서 확인하면 브라우저가 먼저 이 주소로 결제 준비를 요청합니다.
    // 성공 응답의 주문번호, 확정 금액, 공개 키로 브라우저가 토스 결제창을 엽니다.
    @PostMapping("/checkout")
    @ResponseBody
    public ResponseEntity<?> checkout(@PathVariable Long rentalId, @RequestParam int amount, Principal principal) {
        try {
            // 요청의 amount는 사용자가 확인한 금액입니다. 서비스에서 저장 금액과 대조 후 반환합니다.
            return ResponseEntity.ok(payments.prepare(rentalId, principal.getName(), amount));
        } catch (ResponseStatusException error) {
            // 신청 상태나 설정이 유효하지 않으면 팝업의 오류 영역에 보여줄 문구를 JSON으로 보냅니다.
            return ResponseEntity.status(error.getStatusCode()).body(Map.of("message", error.getReason()));
        }
    }

    // success는 토스에서 결제수단 인증을 마친 뒤 돌아오는 주소입니다.
    // 이 GET에서는 금액이나 상태를 확정하지 않고, CSRF 토큰이 포함된 확인 POST 폼을 렌더링합니다.
    @GetMapping("/success")
    public String success(@PathVariable Long rentalId, @RequestParam String orderId,
                          @RequestParam String paymentKey, @RequestParam int amount, Model model) {
        model.addAttribute("rentalId", rentalId);
        // 주문번호는 로컬 주문을, paymentKey는 토스 쪽 결제 건을 찾을 때 사용합니다.
        model.addAttribute("orderId", orderId);
        model.addAttribute("paymentKey", paymentKey);
        model.addAttribute("amount", amount);
        return "payment/confirm";
    }

    // 최초 인증 콜백의 확인 폼과 상세 화면의 결제 확인 버튼이 함께 쓰는 주소입니다.
    // 재확인 버튼에는 인증 파라미터가 없으므로 서버에 앞서 저장한 인증 정보를 사용합니다.
    @PostMapping("/confirm")
    public String confirm(@PathVariable Long rentalId, @RequestParam(required = false) String orderId,
                          @RequestParam(required = false) String paymentKey, @RequestParam(required = false) Integer amount,
                          Principal principal, RedirectAttributes flash) {
        try {
            if (orderId != null && paymentKey != null && amount != null) {
                // 인증 정보를 먼저 검증하고 저장해야 승인 응답을 잃어도 같은 결제를 조회할 수 있습니다.
                payments.saveAuthorization(rentalId, principal.getName(), orderId, paymentKey, amount);
            }
            // 서버 확인 결과에 맞는 문구를 다음 상세 화면에서 한 번 표시합니다.
            switch (payments.confirm(rentalId, principal.getName())) {
                case PAID -> flash.addFlashAttribute("paymentMessage", "결제가 완료되어 대여 중으로 변경됐습니다.");
                case REJECTED -> flash.addFlashAttribute("paymentError", "결제가 완료되지 않았습니다. 다시 결제해 주세요.");
                case PENDING -> flash.addFlashAttribute("paymentError", "결제 결과를 아직 확인하지 못했습니다. 결제 확인을 다시 눌러 주세요.");
            }
        } catch (ResponseStatusException error) {
            // 금액 불일치나 신청 상태 변경처럼 서비스가 거절한 이유를 상세 화면에 표시합니다.
            flash.addFlashAttribute("paymentError", error.getReason());
        }
        return detail(rentalId, flash);
    }

    // 토스에서 실패하거나 사용자가 중단하고 돌아오면 안내만 표시합니다. 대여 상태는 여기서 바꾸지 않습니다.
    @GetMapping("/fail")
    public String fail(@PathVariable Long rentalId, RedirectAttributes flash) {
        flash.addFlashAttribute("paymentError", "결제가 완료되지 않았습니다. 결제 상태를 확인해 주세요.");
        return detail(rentalId, flash);
    }

    @PostMapping("/demo-complete")
    public String completeDemo(@PathVariable Long rentalId, @RequestParam String orderId,
                               Principal principal, RedirectAttributes flash) {
        payments.completeDemo(rentalId, principal.getName(), orderId);
        flash.addFlashAttribute("paymentMessage", "시연 결제가 완료되어 대여가 시작됐습니다.");
        return detail(rentalId, flash);
    }

    // 신청 번호를 URL에 붙이고 대여자 상세 화면으로 돌아갑니다. 결제 결과 문구는 플래시 데이터로 전달됩니다.
    private String detail(Long rentalId, RedirectAttributes flash) {
        flash.addAttribute("rentalId", rentalId);
        return "redirect:/rental/borrower-list/detail";
    }
}
