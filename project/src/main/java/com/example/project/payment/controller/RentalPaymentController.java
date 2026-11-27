package com.example.project.payment.controller;

import com.example.project.payment.service.RentalPaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.Map;

@Controller
@RequiredArgsConstructor
@RequestMapping("/rental/payments/{rentalId}")
public class RentalPaymentController {
    private final RentalPaymentService payments;

    @PostMapping("/checkout")
    @ResponseBody
    public ResponseEntity<?> checkout(@PathVariable Long rentalId, @RequestParam int amount, Principal principal) {
        try {
            return ResponseEntity.ok(payments.prepare(rentalId, principal.getName(), amount));
        } catch (ResponseStatusException error) {
            return ResponseEntity.status(error.getStatusCode()).body(Map.of("message", error.getReason()));
        }
    }

    @GetMapping("/success")
    public String success(@PathVariable Long rentalId, @RequestParam String orderId,
                          @RequestParam String paymentKey, @RequestParam int amount, Model model) {
        model.addAttribute("rentalId", rentalId);
        model.addAttribute("orderId", orderId);
        model.addAttribute("paymentKey", paymentKey);
        model.addAttribute("amount", amount);
        return "payment/confirm";
    }

    @PostMapping("/confirm")
    public String confirm(@PathVariable Long rentalId, @RequestParam(required = false) String orderId,
                          @RequestParam(required = false) String paymentKey, @RequestParam(required = false) Integer amount,
                          Principal principal, RedirectAttributes flash) {
        try {
            if (orderId != null && paymentKey != null && amount != null) {
                payments.saveAuthorization(rentalId, principal.getName(), orderId, paymentKey, amount);
            }
            switch (payments.confirm(rentalId, principal.getName())) {
                case PAID -> flash.addFlashAttribute("paymentMessage", "결제가 완료되어 대여 중으로 변경됐습니다.");
                case REJECTED -> flash.addFlashAttribute("paymentError", "결제가 완료되지 않았습니다. 다시 결제해 주세요.");
                case PENDING -> flash.addFlashAttribute("paymentError", "결제 결과를 아직 확인하지 못했습니다. 결제 확인을 다시 눌러 주세요.");
            }
        } catch (ResponseStatusException error) {
            flash.addFlashAttribute("paymentError", error.getReason());
        }
        return detail(rentalId, flash);
    }

    @GetMapping("/fail")
    public String fail(@PathVariable Long rentalId, RedirectAttributes flash) {
        flash.addFlashAttribute("paymentError", "결제가 완료되지 않았습니다. 결제 상태를 확인해 주세요.");
        return detail(rentalId, flash);
    }

    private String detail(Long rentalId, RedirectAttributes flash) {
        flash.addAttribute("rentalId", rentalId);
        return "redirect:/rental/borrower-list/detail";
    }
}
