package com.example.project.payment.service;

import com.example.project.payment.entity.RentalPayment;
import com.example.project.payment.repository.RentalPaymentRepository;
import com.example.project.rental.entity.RentalEntity;
import com.example.project.rental.repository.RentalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class RentalPaymentService {
    private final RentalRepository rentals;
    private final RentalPaymentRepository payments;
    private final TossPaymentsClient toss;

    @Transactional(readOnly = true)
    public Summary summary(Long rentalId) {
        return payments.findById(rentalId)
                .map(payment -> new Summary(payment.getAmount(), payment.getPaidAt() != null,
                        payment.getPaymentKey() != null && payment.getPaidAt() == null))
                .orElseGet(() -> rentals.findById(rentalId)
                        .filter(rental -> "승인".equals(rental.getRentalStatus()))
                        .map(rental -> new Summary(rental.getItem().getPrice(), false, false))
                        .orElse(null));
    }

    @Transactional
    public Checkout prepare(Long rentalId, String username, int displayedAmount) {
        RentalEntity rental = lockBorrowerRental(rentalId, username);
        requireApproved(rental);
        requireConfigured();

        // 기존 승인 건에는 결제 내역이 없으므로 첫 결제 요청에 생성합니다.
        RentalPayment payment = payments.findById(rentalId)
                .orElseGet(() -> payments.save(new RentalPayment(rental, validateLegacyAmount(rental, displayedAmount))));
        if (payment.getAmount() != displayedAmount) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "결제 금액을 다시 확인해 주세요.");
        }
        if (payment.getPaymentKey() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "진행 중인 결제가 있습니다. 상세 화면을 새로고침해 주세요.");
        }
        return new Checkout(payment.getOrderId(), payment.getAmount(), toss.getClientKey());
    }

    // 인증 정보를 승인 호출 전에 저장해 네트워크 오류가 나도 같은 주문으로 확인할 수 있게 합니다.
    @Transactional
    public void saveAuthorization(Long rentalId, String username, String orderId, String paymentKey, int amount) {
        RentalEntity rental = lockBorrowerRental(rentalId, username);
        RentalPayment payment = payments.findById(rentalId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "결제 주문이 없습니다."));
        if (!payment.getOrderId().equals(orderId) || payment.getAmount() != amount
                || paymentKey.isBlank() || paymentKey.length() > 200) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "결제 주문 정보가 일치하지 않습니다.");
        }
        if (payment.getPaymentKey() != null && !payment.getPaymentKey().equals(paymentKey)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 확인 중인 결제가 있습니다.");
        }
        if (payment.getPaidAt() == null) {
            requireApproved(rental);
            requireConfigured();
            payment.authorize(paymentKey);
        }
    }

    @Transactional
    public TossPaymentsClient.Result confirm(Long rentalId, String username) {
        RentalEntity rental = lockBorrowerRental(rentalId, username);
        RentalPayment payment = payments.findById(rentalId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "결제 주문이 없습니다."));
        if (payment.getPaidAt() != null) {
            return TossPaymentsClient.Result.PAID;
        }
        requireApproved(rental);
        requireConfigured();
        if (payment.getPaymentKey() == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "결제창에서 결제 인증을 완료해 주세요.");
        }

        var result = toss.confirm(payment.getOrderId(), payment.getPaymentKey(), payment.getAmount());
        if (result == TossPaymentsClient.Result.PAID) {
            payment.complete();
        } else if (result == TossPaymentsClient.Result.REJECTED) {
            payment.retryWithNewOrder();
        }
        return result;
    }

    private RentalEntity lockBorrowerRental(Long rentalId, String username) {
        RentalEntity rental = rentals.findByIdForUpdate(rentalId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "대여 신청을 찾을 수 없습니다."));
        if (!rental.getMember().getUsername().equals(username)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "본인의 대여 신청만 결제할 수 있습니다.");
        }
        return rental;
    }

    private int validateLegacyAmount(RentalEntity rental, int displayedAmount) {
        Integer amount = rental.getItem().getPrice();
        if (amount == null || amount < RentalPayment.MIN_CARD_AMOUNT || amount != displayedAmount) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "결제 금액을 다시 확인해 주세요.");
        }
        return amount;
    }

    private void requireApproved(RentalEntity rental) {
        if (!"승인".equals(rental.getRentalStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "승인된 대여 신청만 결제할 수 있습니다.");
        }
    }

    private void requireConfigured() {
        if (!toss.isConfigured()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "토스페이먼츠 결제창형 테스트 키를 확인해 주세요.");
        }
    }

    public record Summary(Integer amount, boolean paid, boolean checking) {
        public boolean isPayable() {
            return amount != null && amount >= RentalPayment.MIN_CARD_AMOUNT;
        }
    }

    public record Checkout(String orderId, int amount, String clientKey) {}
}
