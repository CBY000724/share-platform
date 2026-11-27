package com.example.project.payment.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Map;
import java.util.Set;

@Component
public class TossPaymentsClient {
    private static final Set<String> REJECTED_CODES = Set.of(
            "REJECT_CARD_COMPANY", "PAY_PROCESS_CANCELED", "PAY_PROCESS_ABORTED", "NOT_FOUND_PAYMENT_SESSION",
            "NOT_FOUND_PAYMENT");

    private final RestClient client;
    private final String clientKey;
    private final boolean configured;

    @Autowired
    public TossPaymentsClient(@Value("${TOSS_PAYMENTS_CLIENT_KEY:}") String clientKey,
                              @Value("${TOSS_PAYMENTS_SECRET_KEY:}") String secretKey) {
        this(clientKey, secretKey, RestClient.builder().requestFactory(requestFactory()));
    }

    TossPaymentsClient(String clientKey, String secretKey, RestClient.Builder builder) {
        this.clientKey = clientKey.strip();
        String serverKey = secretKey.strip();
        this.configured = this.clientKey.startsWith("test_gck_") && serverKey.startsWith("test_gsk_");
        this.client = builder.baseUrl("https://api.tosspayments.com")
                .defaultHeaders(headers -> headers.setBasicAuth(serverKey, ""))
                .build();
    }

    private static JdkClientHttpRequestFactory requestFactory() {
        var requestFactory = new JdkClientHttpRequestFactory(HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(3)).build());
        requestFactory.setReadTimeout(Duration.ofSeconds(5));
        return requestFactory;
    }

    public boolean isConfigured() {
        return configured;
    }

    public String getClientKey() {
        return clientKey;
    }

    public Result confirm(String orderId, String paymentKey, int amount) {
        try {
            var payment = client.post().uri("/v1/payments/confirm")
                    .header("Idempotency-Key", orderId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("orderId", orderId, "paymentKey", paymentKey, "amount", amount))
                    .retrieve().body(PaymentResponse.class);
            return result(payment, orderId, paymentKey, amount);
        } catch (RestClientException error) {
            // 승인 응답을 받지 못했어도 PG에서 결제가 완료됐을 수 있습니다.
            return recover(orderId, paymentKey, amount, error);
        }
    }

    private Result recover(String orderId, String paymentKey, int amount, RestClientException approvalError) {
        try {
            var payment = client.get().uri("/v1/payments/{paymentKey}", paymentKey)
                    .retrieve().body(PaymentResponse.class);
            return result(payment, orderId, paymentKey, amount);
        } catch (RestClientResponseException lookupError) {
            if (lookupError.getStatusCode().value() == 404
                    && approvalError instanceof RestClientResponseException responseError
                    && isRejected(responseError)) {
                return Result.REJECTED;
            }
            return Result.PENDING;
        } catch (RestClientException lookupError) {
            return Result.PENDING;
        }
    }

    private boolean isRejected(RestClientResponseException error) {
        try {
            var response = error.getResponseBodyAs(ErrorResponse.class);
            return response != null && response.code() != null && REJECTED_CODES.contains(response.code());
        } catch (RestClientException | IllegalStateException invalidResponse) {
            return false;
        }
    }

    private Result result(PaymentResponse payment, String orderId, String paymentKey, int amount) {
        if (payment == null || !orderId.equals(payment.orderId()) || !paymentKey.equals(payment.paymentKey())
                || !"KRW".equals(payment.currency()) || !Integer.valueOf(amount).equals(payment.totalAmount())) {
            return Result.PENDING;
        }
        return switch (payment.status() == null ? "" : payment.status()) {
            case "DONE" -> Result.PAID;
            case "ABORTED", "EXPIRED", "CANCELED" -> Result.REJECTED;
            default -> Result.PENDING;
        };
    }

    public enum Result { PAID, REJECTED, PENDING }

    private record PaymentResponse(String orderId, String paymentKey, String currency, Integer totalAmount,
                                   String status) {}

    private record ErrorResponse(String code) {}
}
