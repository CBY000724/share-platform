package com.example.project.payment.service;

// 주문번호, 확정 금액, 토스 인증 값과 완료 시각을 담는 결제 엔티티입니다.
import com.example.project.payment.entity.RentalPayment;
// 대여 ID로 결제 주문을 찾거나 저장하는 JPA 저장소입니다.
import com.example.project.payment.repository.RentalPaymentRepository;
// 결제할 수 있는 대여인지 검사하고, 결제 완료 후 상태를 변경할 때 사용하는 엔티티입니다.
import com.example.project.rental.entity.RentalEntity;
// 결제와 취소가 겹치지 않도록 대여 행을 잠그고 조회합니다.
import com.example.project.rental.repository.RentalRepository;
// 세 의존성을 받는 생성자를 Lombok으로 생성합니다.
import lombok.RequiredArgsConstructor;
import org.springframework.core.env.Environment;
// 신청이 없거나 권한과 상태가 맞지 않을 때 반환할 HTTP 상태를 사용합니다.
import org.springframework.http.HttpStatus;
// 이 클래스를 스프링의 서비스 빈으로 등록합니다.
import org.springframework.stereotype.Service;
// DB 조회와 변경을 트랜잭션 단위로 처리하고, 쓰기 잠금이 유지되는 범위를 지정합니다.
import org.springframework.transaction.annotation.Transactional;
// 컨트롤러에 HTTP 상태와 오류 문구를 함께 전달합니다.
import org.springframework.web.server.ResponseStatusException;

// 결제 전 대여 정보 검증과, 토스 승인 결과를 프로젝트의 대여 상태에 반영하는 흐름을 담당합니다.
@Service
@RequiredArgsConstructor
public class RentalPaymentService {
    // 대여 신청과 결제 주문은 별개로 조회하고, 외부 PG 요청은 TossPaymentsClient에 맡깁니다.
    private final RentalRepository rentals;
    private final RentalPaymentRepository payments;
    private final TossPaymentsClient toss;
    private final Environment environment;

    // 상세 화면에 금액, 결제 완료 여부, 결과를 다시 확인해야 하는지 읽기 전용으로 전달합니다.
    // 컨트롤러는 대여 신청이 로그인한 사용자 것인지 확인한 뒤 이 메서드를 호출합니다.
    @Transactional(readOnly = true)
    public Summary summary(Long rentalId) {
        return payments.findById(rentalId)
                // 결제 키가 있고 완료 시각이 없으면 화면에 결제 확인 버튼을 표시합니다.
                // 승인 시 RentalPayment에 이미 "1일 대여료 × 일수" 확정 금액이 저장되어 있으므로 그 값을 그대로 보여줍니다.
                .map(payment -> new Summary(payment.getAmount(), payment.getPaidAt() != null,
                        payment.getPaymentKey() != null && payment.getPaidAt() == null))
                // 결제 기능 도입 전에 승인되어 RentalPayment 행이 아직 없는 기존 데이터(레거시)의 경우,
                // 이전에는 rental.getItem().getPrice()(1회 금액)를 썼지만 이제는 일수 계산 기준(1일 대여료 × 일수)으로 통일합니다.
                .orElseGet(() -> rentals.findById(rentalId)
                        .filter(rental -> "승인".equals(rental.getRentalStatus()))
                        .map(rental -> new Summary(rental.calculateTotalAmount(), false, false))
                        .orElse(null));
    }

    // 주의사항 팝업에서 확인을 누르면 토스 결제창이 필요로 하는 주문 정보를 준비합니다.
    @Transactional
    public Checkout prepare(Long rentalId, String username, int displayedAmount) {
        // 결제 준비, 인증 저장, 승인 확인은 같은 대여 행을 잠급니다. 대여 취소와 상태 변경 순서를 맞춥니다.
        RentalEntity rental = lockBorrowerRental(rentalId, username);
        requireApproved(rental);
        boolean demo = environment.matchesProfiles("payment-demo");
        if (demo) {
            if (!isDemoEnabled()) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "시연 결제는 H2 인메모리 DB에서만 사용할 수 있습니다.");
            }
            if (!toss.getClientKey().startsWith("test_gck_")) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "토스페이먼츠 결제창 테스트 클라이언트 키를 확인해 주세요.");
            }
        } else {
            requireConfigured();
        }

        // 기존 승인 건에는 결제 내역이 없으므로 첫 결제 요청에 생성합니다.
        RentalPayment payment = payments.findById(rentalId)
                .orElseGet(() -> payments.save(new RentalPayment(rental, validateLegacyAmount(rental, displayedAmount))));
        // 브라우저에서 보낸 금액은 비교에만 쓰고, 토스 결제창에는 서버가 저장한 금액을 전달합니다.
        if (payment.getAmount() != displayedAmount) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "결제 금액을 다시 확인해 주세요.");
        }
        // 이미 인증을 받은 주문은 새 결제창을 열기 전에 그 주문의 최종 결과를 먼저 확인합니다.
        if (payment.getPaymentKey() != null || payment.getPaidAt() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "진행 중인 결제가 있습니다. 상세 화면을 새로고침해 주세요.");
        }
        // 브라우저에서 쓰는 클라이언트 키만 반환합니다. 시크릿 키는 토스 서버 호출에 사용합니다.
        return new Checkout(payment.getOrderId(), payment.getAmount(), toss.getClientKey(), demo);
    }

    @Transactional
    public void completeDemo(Long rentalId, String username, String orderId) {
        if (!isDemoEnabled()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "시연 결제 경로를 사용할 수 없습니다.");
        }
        RentalEntity rental = lockBorrowerRental(rentalId, username);
        RentalPayment payment = payments.findById(rentalId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "결제 주문이 없습니다."));
        if (!payment.getOrderId().equals(orderId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "결제 주문 정보가 일치하지 않습니다.");
        }
        if (payment.getPaymentKey() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "토스 인증이 진행된 주문은 시연 결제로 완료할 수 없습니다.");
        }
        if (payment.getPaidAt() == null) {
            requireApproved(rental);
            payment.complete();
        }
    }

    private boolean isDemoEnabled() {
        return environment.matchesProfiles("payment-demo")
                && environment.getProperty("spring.datasource.url", "").startsWith("jdbc:h2:mem:");
    }

    // 인증 정보를 승인 호출 전에 저장해 네트워크 오류가 나도 같은 주문으로 확인할 수 있게 합니다.
    @Transactional
    public void saveAuthorization(Long rentalId, String username, String orderId, String paymentKey, int amount) {
        RentalEntity rental = lockBorrowerRental(rentalId, username);
        // 결제창을 열기 전에 저장한 주문을 기준으로 리다이렉트 파라미터를 검사합니다.
        RentalPayment payment = payments.findById(rentalId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "결제 주문이 없습니다."));
        if (!payment.getOrderId().equals(orderId) || payment.getAmount() != amount
                || paymentKey.isBlank() || paymentKey.length() > 200) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "결제 주문 정보가 일치하지 않습니다.");
        }
        if (payment.getPaymentKey() != null && !payment.getPaymentKey().equals(paymentKey)) {
            // 먼저 저장한 인증 값과 다른 값이 오면 처리 중인 결제가 바뀌지 않도록 거절합니다.
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 확인 중인 결제가 있습니다.");
        }
        // 같은 콜백을 다시 받는 경우에 이미 완료된 주문은 그대로 둡니다.
        if (payment.getPaidAt() == null) {
            requireApproved(rental);
            requireConfigured();
            payment.authorize(paymentKey);
        }
    }

    // 첫 승인 요청과 상세 화면의 결제 확인 재시도가 이 메서드를 함께 사용합니다.
    @Transactional
    public TossPaymentsClient.Result confirm(Long rentalId, String username) {
        RentalEntity rental = lockBorrowerRental(rentalId, username);
        RentalPayment payment = payments.findById(rentalId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "결제 주문이 없습니다."));
        // 같은 완료 요청이 반복되면 저장된 성공 결과를 반환하고 PG에 다시 승인 요청을 보내지 않습니다.
        if (payment.getPaidAt() != null) {
            return TossPaymentsClient.Result.PAID;
        }
        requireApproved(rental);
        requireConfigured();
        // 토스 인증을 마친 결제만 승인 API에 보낼 수 있습니다.
        if (payment.getPaymentKey() == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "결제창에서 결제 인증을 완료해 주세요.");
        }

        // 서버의 주문번호, 인증 값, 확정 금액으로 토스에 승인 결과를 요청합니다.
        var result = toss.confirm(payment.getOrderId(), payment.getPaymentKey(), payment.getAmount());
        if (result == TossPaymentsClient.Result.PAID) {
            // 결제 완료 시각과 대여중 상태가 같은 DB 트랜잭션에서 반영됩니다.
            payment.complete();
        } else if (result == TossPaymentsClient.Result.REJECTED) {
            // 실패가 확정된 경우에만 새 주문번호로 결제를 재시도할 수 있게 합니다.
            payment.retryWithNewOrder();
        }
        // 결과가 아직 불확실하면 기존 인증 값을 보존해 나중에 동일한 결제를 확인할 수 있게 합니다.
        return result;
    }

    // URL의 대여 ID로 조회하고, 저장된 신청자 아이디와 로그인 아이디가 같은지 확인합니다.
    private RentalEntity lockBorrowerRental(Long rentalId, String username) {
        RentalEntity rental = rentals.findByIdForUpdate(rentalId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "대여 신청을 찾을 수 없습니다."));
        if (!rental.getMember().getUsername().equals(username)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "본인의 대여 신청만 결제할 수 있습니다.");
        }
        return rental;
    }

    // 기존 승인 건(레거시)에 첫 결제 주문을 만들 때, 사용자에게 보였던 총 금액이 서버가 계산한 총 금액(1일 대여료 × 일수)과 같은지 확인합니다.
    private int validateLegacyAmount(RentalEntity rental, int displayedAmount) {
        Integer amount;
        try {
            // 이전 코드: Integer amount = rental.getItem().getPrice();
            // 이제는 summary()와 똑같이 일수 기준 총 금액으로 계산해서 화면 금액(displayedAmount)과 비교합니다.
            amount = rental.calculateTotalAmount();
        } catch (IllegalArgumentException error) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, error.getMessage());
        }
        if (amount == null || amount < RentalPayment.MIN_CARD_AMOUNT || amount != displayedAmount) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "결제 금액을 다시 확인해 주세요.");
        }
        return amount;
    }

    // 소유자 승인 뒤 결제 전까지 내부 상태가 승인입니다. 나머지 상태에서는 새 결제를 처리할 수 없습니다.
    private void requireApproved(RentalEntity rental) {
        if (!"승인".equals(rental.getRentalStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "승인된 대여 신청만 결제할 수 있습니다.");
        }
    }

    // 공개 테스트 클라이언트 키와 서버 테스트 키의 형식이 갖춰져 있는지 확인합니다.
    private void requireConfigured() {
        if (environment.matchesProfiles("payment-demo")) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "시연 모드에서는 토스 결제를 승인할 수 없습니다.");
        }
        if (!toss.isConfigured()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "토스페이먼츠 결제창형 테스트 키를 확인해 주세요.");
        }
    }

    // 대여 상세에 전달할 금액, 완료 여부, 확인 중 여부만 담습니다.
    public record Summary(Integer amount, boolean paid, boolean checking) {
        // 결제 버튼은 금액이 있으며 카드 결제 최소 금액 이상일 때 사용할 수 있습니다.
        public boolean isPayable() {
            return amount != null && amount >= RentalPayment.MIN_CARD_AMOUNT;
        }
    }

    // 결제창 초기화에 필요한 공개 정보만 JSON으로 전달합니다.
    public record Checkout(String orderId, int amount, String clientKey, boolean demo) {}
}
