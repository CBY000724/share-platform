package com.example.project.payment.service;

// 여러 생성자 중 스프링이 사용할 생성자를 지정합니다.
import org.springframework.beans.factory.annotation.Autowired;
// application.properties나 환경 변수에서 설정값을 읽어 생성자에 넣습니다.
import org.springframework.beans.factory.annotation.Value;
// 토스 승인 요청의 본문 형식을 JSON으로 지정합니다.
import org.springframework.http.MediaType;
// Java HTTP 클라이언트를 Spring RestClient에 연결합니다.
import org.springframework.http.client.JdkClientHttpRequestFactory;
// 토스 연동 클래스를 스프링이 관리하는 빈으로 등록합니다.
import org.springframework.stereotype.Component;
// 서버에서 토스페이먼츠 API에 HTTP 요청을 보냅니다.
import org.springframework.web.client.RestClient;
// 네트워크 오류, 타임아웃 등 요청을 완료하지 못한 경우를 처리합니다.
import org.springframework.web.client.RestClientException;
// 토스가 오류 응답을 보냈을 때 HTTP 상태와 응답 본문을 읽습니다.
import org.springframework.web.client.RestClientResponseException;

// JDK의 HTTP 연결 설정을 만듭니다.
import java.net.http.HttpClient;
// 연결·읽기 제한 시간을 초 단위로 지정합니다.
import java.time.Duration;
// 결제 승인에 보낼 주문번호, 금액, 결제 키를 JSON으로 묶습니다.
import java.util.Map;
// 재시도할 수 있는 실패 사유 코드 목록을 보관합니다.
import java.util.Set;

// 브라우저의 결제창은 JavaScript SDK가 열고, 서버의 결제 승인과 상태 조회는 이 클래스가 담당합니다.
@Component
public class TossPaymentsClient {
    // 승인 API가 이 응답을 보내고 결제 조회에도 결과가 없으면 실패로 처리할 수 있습니다.
    private static final Set<String> REJECTED_CODES = Set.of(
            "REJECT_CARD_COMPANY", "PAY_PROCESS_CANCELED", "PAY_PROCESS_ABORTED", "NOT_FOUND_PAYMENT_SESSION",
            "NOT_FOUND_PAYMENT");

    private final RestClient client;
    private final String clientKey;
    // 키 접두어를 검사한 결과입니다. 실제로 사용할 수 있는 조합인지 최종 판단하는 곳은 토스 서버입니다.
    private final boolean configured;

    // 앱 실행 시 테스트 키를 읽습니다. 설정을 못 찾으면 : 뒤의 기본값인 빈 문자열을 사용합니다.
    @Autowired
    public TossPaymentsClient(@Value("${TOSS_PAYMENTS_CLIENT_KEY:}") String clientKey,
                              @Value("${TOSS_PAYMENTS_SECRET_KEY:}") String secretKey) {
        this(clientKey, secretKey, RestClient.builder().requestFactory(requestFactory()));
    }

    // 별도의 Builder를 받을 수 있어 테스트에서 실제 토스 서버 대신 모의 응답을 쓸 수 있습니다.
    TossPaymentsClient(String clientKey, String secretKey, RestClient.Builder builder) {
        // 설정을 복사하면서 들어간 앞뒤 공백을 제거하고, 결제창형 테스트 키 접두어를 확인합니다.
        this.clientKey = clientKey.strip();
        String serverKey = secretKey.strip();
        this.configured = this.clientKey.startsWith("test_gck_") && serverKey.startsWith("test_gsk_");
        // 토스 API는 서버 시크릿 키를 Basic 인증의 아이디로 사용하고 비밀번호는 빈 값으로 둡니다.
        this.client = builder.baseUrl("https://api.tosspayments.com")
                .defaultHeaders(headers -> headers.setBasicAuth(serverKey, ""))
                .build();
    }

    // 네트워크 응답을 무한히 기다리지 않도록 연결 3초, 응답 읽기 5초 제한을 둡니다.
    private static JdkClientHttpRequestFactory requestFactory() {
        var requestFactory = new JdkClientHttpRequestFactory(HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(3)).build());
        requestFactory.setReadTimeout(Duration.ofSeconds(5));
        return requestFactory;
    }

    // 결제 준비 전에 앱의 키 설정을 검사하는 데 사용합니다.
    public boolean isConfigured() {
        return configured;
    }

    // 브라우저가 SDK를 초기화할 때 쓰는 공개 클라이언트 키를 제공합니다.
    public String getClientKey() {
        return clientKey;
    }

    // 토스의 인증 성공 콜백을 받은 후, 서버에서 승인 API를 호출합니다.
    public Result confirm(String orderId, String paymentKey, int amount) {
        try {
            // 주문번호를 멱등키로 사용해 같은 주문의 승인 요청이 반복돼도 중복 처리를 막습니다.
            var payment = client.post().uri("/v1/payments/confirm")
                    .header("Idempotency-Key", orderId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("orderId", orderId, "paymentKey", paymentKey, "amount", amount))
                    .retrieve().body(PaymentResponse.class);
            // API 응답의 주문 정보와 결제 상태를 검사한 결과만 서비스에 전달합니다.
            return result(payment, orderId, paymentKey, amount);
        } catch (RestClientException error) {
            // 승인 응답을 받지 못했어도 PG에서 결제가 완료됐을 수 있습니다.
            return recover(orderId, paymentKey, amount, error);
        }
    }

    // 승인 응답을 받지 못한 경우 결제 키로 토스에 조회해 실제 완료 여부를 다시 확인합니다.
    private Result recover(String orderId, String paymentKey, int amount, RestClientException approvalError) {
        try {
            var payment = client.get().uri("/v1/payments/{paymentKey}", paymentKey)
                    .retrieve().body(PaymentResponse.class);
            return result(payment, orderId, paymentKey, amount);
        } catch (RestClientResponseException lookupError) {
            // 조회 결과가 없고 승인 응답에도 확정 실패 코드가 있을 때만 새로 시도할 수 있게 합니다.
            if (lookupError.getStatusCode().value() == 404
                    && approvalError instanceof RestClientResponseException responseError
                    && isRejected(responseError)) {
                return Result.REJECTED;
            }
            // 결과를 단정할 수 없으면 같은 주문의 결과를 다시 확인하도록 보류합니다.
            return Result.PENDING;
        } catch (RestClientException lookupError) {
            return Result.PENDING;
        }
    }

    // 토스의 오류 본문을 읽습니다. JSON을 읽을 수 없으면 확정 실패로 취급하지 않습니다.
    private boolean isRejected(RestClientResponseException error) {
        try {
            var response = error.getResponseBodyAs(ErrorResponse.class);
            return response != null && response.code() != null && REJECTED_CODES.contains(response.code());
        } catch (RestClientException | IllegalStateException invalidResponse) {
            return false;
        }
    }

    // 토스 응답이 확인 중인 주문과 같은지 먼저 대조합니다.
    private Result result(PaymentResponse payment, String orderId, String paymentKey, int amount) {
        if (payment == null || !orderId.equals(payment.orderId()) || !paymentKey.equals(payment.paymentKey())
                || !"KRW".equals(payment.currency()) || !Integer.valueOf(amount).equals(payment.totalAmount())) {
            return Result.PENDING;
        }
        // DONE만 완료로 처리합니다. 상태가 빠졌거나 아직 진행 중이면 확인 대기로 남깁니다.
        return switch (payment.status() == null ? "" : payment.status()) {
            case "DONE" -> Result.PAID;
            case "ABORTED", "EXPIRED", "CANCELED" -> Result.REJECTED;
            default -> Result.PENDING;
        };
    }

    // 결제 서비스에 전달할 최종 분류입니다. 완료, 재시도 가능한 실패, 확인 대기 순서입니다.
    public enum Result { PAID, REJECTED, PENDING }

    // 승인·조회 응답에서 주문 일치와 완료 여부를 판단할 때 사용하는 필드만 읽습니다.
    private record PaymentResponse(String orderId, String paymentKey, String currency, Integer totalAmount,
                                   String status) {}

    // 승인 실패 응답에서는 실패 사유 코드만 읽습니다.
    private record ErrorResponse(String code) {}
}
