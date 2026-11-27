package com.example.project.payment.service;

// JUnit 테스트 메서드 표시입니다.
import org.junit.jupiter.api.Test;
// 승인 POST, 결제 조회 GET을 구분할 때 사용합니다.
import org.springframework.http.HttpMethod;
// 모의 토스 응답의 본문이 JSON임을 지정합니다.
import org.springframework.http.MediaType;
// 실제 네트워크로 보내지 않고 RestClient의 요청을 가로챕니다.
import org.springframework.test.web.client.MockRestServiceServer;
// 운영 코드가 쓰는 것과 같은 HTTP 클라이언트 Builder를 만듭니다.
import org.springframework.web.client.RestClient;

// 클라이언트의 설정 결과와 최종 결제 결과를 검증합니다.
import static org.assertj.core.api.Assertions.assertThat;
// 발송할 요청의 주소, 메서드, 헤더를 검사합니다.
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
// 승인 서버 오류와 이후 조회 성공 응답을 만들어 줍니다.
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class TossPaymentsClientTests {
    // 테스트 키의 공백을 정리하고, 결제창형 클라이언트 키와 다른 유형의 시크릿 키 조합을 거르는지 검사합니다.
    @Test void acceptsPaymentWindowTestKeysAndRejectsMixedPairs() {
        var widget = new TossPaymentsClient(" test_gck_fixture ", "test_gsk_fixture", RestClient.builder());
        assertThat(widget.isConfigured()).isTrue();
        assertThat(widget.getClientKey()).isEqualTo("test_gck_fixture");

        var mixed = new TossPaymentsClient("test_gck_fixture", "test_sk_fixture", RestClient.builder());
        assertThat(mixed.isConfigured()).isFalse();
    }

    // 승인 POST가 서버 오류를 반환해도 결제 키로 다시 조회해 완료 상태를 확인할 수 있는지 검사합니다.
    @Test void widgetConfirmRecoversByPaymentKeyAfterAnUncertainApproval() {
        var builder = RestClient.builder();
        var server = MockRestServiceServer.bindTo(builder).build();
        var widget = new TossPaymentsClient("test_gck_fixture", "test_gsk_fixture", builder);

        // 첫 호출은 주문번호가 포함된 멱등키를 보내고, 응답은 서버 오류인 상황을 모의합니다.
        server.expect(requestTo("https://api.tosspayments.com/v1/payments/confirm"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Idempotency-Key", "order-fixture"))
                .andRespond(withServerError());
        // 이후 조회에서는 같은 주문번호·결제 키·금액의 결제가 이미 완료된 응답을 돌려줍니다.
        server.expect(requestTo("https://api.tosspayments.com/v1/payments/payment-fixture"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        { "orderId": "order-fixture", "paymentKey": "payment-fixture",
                          "status": "DONE", "currency": "KRW", "totalAmount": 12000 }
                        """, MediaType.APPLICATION_JSON));

        assertThat(widget.confirm("order-fixture", "payment-fixture", 12000))
                .isEqualTo(TossPaymentsClient.Result.PAID);
        // 위에서 기대한 승인과 조회 두 요청이 실제로 호출됐는지 최종 검증합니다.
        server.verify();
    }
}
