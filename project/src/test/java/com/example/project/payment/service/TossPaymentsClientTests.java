package com.example.project.payment.service;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class TossPaymentsClientTests {
    @Test void acceptsPaymentWindowTestKeysAndRejectsMixedPairs() {
        var widget = new TossPaymentsClient(" test_gck_fixture ", "test_gsk_fixture", RestClient.builder());
        assertThat(widget.isConfigured()).isTrue();
        assertThat(widget.getClientKey()).isEqualTo("test_gck_fixture");

        var mixed = new TossPaymentsClient("test_gck_fixture", "test_sk_fixture", RestClient.builder());
        assertThat(mixed.isConfigured()).isFalse();
    }

    @Test void widgetConfirmRecoversByPaymentKeyAfterAnUncertainApproval() {
        var builder = RestClient.builder();
        var server = MockRestServiceServer.bindTo(builder).build();
        var widget = new TossPaymentsClient("test_gck_fixture", "test_gsk_fixture", builder);

        server.expect(requestTo("https://api.tosspayments.com/v1/payments/confirm"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Idempotency-Key", "order-fixture"))
                .andRespond(withServerError());
        server.expect(requestTo("https://api.tosspayments.com/v1/payments/payment-fixture"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        { "orderId": "order-fixture", "paymentKey": "payment-fixture",
                          "status": "DONE", "currency": "KRW", "totalAmount": 12000 }
                        """, MediaType.APPLICATION_JSON));

        assertThat(widget.confirm("order-fixture", "payment-fixture", 12000))
                .isEqualTo(TossPaymentsClient.Result.PAID);
        server.verify();
    }
}
