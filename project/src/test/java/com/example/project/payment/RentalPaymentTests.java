package com.example.project.payment;

import com.example.project.item.entity.ItemEntity;
import com.example.project.item.repository.ItemRepository;
import com.example.project.member.entity.MemberEntity;
import com.example.project.member.repository.MemberRepository;
import com.example.project.payment.repository.RentalPaymentRepository;
import com.example.project.payment.service.TossPaymentsClient;
import com.example.project.rental.entity.RentalEntity;
import com.example.project.rental.repository.RentalRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:rental-payment-tests;DB_CLOSE_DELAY=-1",
    "spring.sql.init.mode=never"
})
class RentalPaymentTests {
    @Autowired WebApplicationContext context;
    @Autowired MemberRepository members;
    @Autowired ItemRepository items;
    @Autowired RentalRepository rentals;
    @Autowired RentalPaymentRepository payments;
    @MockitoBean TossPaymentsClient toss;

    MockMvc mvc;
    String lender;
    String borrower;
    Long rentalId;
    Long itemId;

    @BeforeEach void setup() {
        mvc = webAppContextSetup(context).apply(springSecurity()).build();
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        lender = "lender" + suffix;
        borrower = "borrower" + suffix;
        var lenderMember = members.save(new MemberEntity(lender, "unused", "소유자", "lender@example.com"));
        var borrowerMember = members.save(new MemberEntity(borrower, "unused", "대여자", "borrower@example.com"));
        var item = items.save(new ItemEntity("캠핑 랜턴", "대여 물품", 12000, null, lenderMember));
        itemId = item.getId();
        var start = LocalDate.now().plusDays(2).atStartOfDay();
        rentalId = rentals.save(new RentalEntity(borrowerMember, item, start, start.plusDays(2), "대여 신청")).getId();
        when(toss.isConfigured()).thenReturn(true);
        when(toss.getClientKey()).thenReturn("test_gck_fixture");
    }

    @Test void ownerApprovalShowsPaymentAndVerifiedPaymentStartsRentalOnce() throws Exception {
        mvc.perform(borrowerDetail()).andExpect(status().isOk())
                .andExpect(content().string(not(containsString("결제하기"))));
        approve();
        var order = payments.findById(rentalId).orElseThrow();
        var item = items.findById(itemId).orElseThrow();
        item.update(item.getTitle(), item.getDescription(), 20000);
        items.save(item);

        mvc.perform(get("/rental/lender-list").with(user(lender))).andExpect(status().isOk())
                .andExpect(content().string(containsString("결제 요청")))
                .andExpect(content().string(not(containsString("대여 시작</button>"))));
        mvc.perform(get("/rental/borrower-list").with(user(borrower))).andExpect(status().isOk())
                .andExpect(content().string(containsString("결제 대기")))
                .andExpect(content().string(containsString("#payment")));
        mvc.perform(borrowerDetail()).andExpect(status().isOk())
                .andExpect(content().string(containsString("결제 전 확인해 주세요")))
                .andExpect(content().string(containsString("12,000원")));
        mvc.perform(checkout().with(csrf()).with(user(borrower)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.amount").value(12000));
        mvc.perform(get(paymentUrl("success")).with(user(borrower)).param("orderId", order.getOrderId())
                        .param("paymentKey", "test-payment").param("amount", "12000"))
                .andExpect(status().isOk()).andExpect(view().name("payment/confirm"));
        assertThat(rentals.findById(rentalId).orElseThrow().getRentalStatus()).isEqualTo("승인");

        when(toss.confirm(order.getOrderId(), "test-payment", 12000)).thenReturn(TossPaymentsClient.Result.PAID);
        mvc.perform(confirm(order.getOrderId(), "12000")).andExpect(status().is3xxRedirection());
        mvc.perform(confirm(order.getOrderId(), "12000")).andExpect(status().is3xxRedirection());
        verify(toss, times(1)).confirm(order.getOrderId(), "test-payment", 12000);
        assertThat(payments.findById(rentalId).orElseThrow().getPaidAt()).isNotNull();
        assertThat(rentals.findById(rentalId).orElseThrow().getRentalStatus()).isEqualTo("대여중");
        mvc.perform(borrowerDetail()).andExpect(content().string(containsString("결제 완료 금액")));
        mvc.perform(post("/rental/lender-pending/approved/return-rental").with(user(lender)).with(csrf())
                        .param("rentalId", rentalId.toString())).andExpect(status().is3xxRedirection());
        mvc.perform(borrowerDetail()).andExpect(content().string(containsString("후기 작성")));
    }

    @Test void checkoutRequiresApprovalBorrowerSessionAndTheStoredAmount() throws Exception {
        mvc.perform(checkout().with(csrf()).with(user(borrower))).andExpect(status().isConflict());
        approve();
        mvc.perform(checkout().with(csrf()).with(user(lender))).andExpect(status().isForbidden());
        mvc.perform(checkout().with(user(borrower))).andExpect(status().isForbidden());
        var order = payments.findById(rentalId).orElseThrow();
        mvc.perform(confirm(order.getOrderId(), "1")).andExpect(flash().attributeExists("paymentError"));
        assertThat(payments.findById(rentalId).orElseThrow().getPaymentKey()).isNull();
        verify(toss, never()).confirm(anyString(), anyString(), anyInt());
    }

    @Test void checkoutProvidesThePublicKeyWithoutExposingTheSecret() throws Exception {
        approve();
        mvc.perform(checkout().with(csrf()).with(user(borrower)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clientKey").value("test_gck_fixture"))
                .andExpect(jsonPath("$.secretKey").doesNotExist());
    }

    @Test void uncertainPaymentCanBeRecheckedAndARejectedAttemptGetsANewOrder() throws Exception {
        approve();
        String orderId = payments.findById(rentalId).orElseThrow().getOrderId();
        when(toss.confirm(orderId, "test-payment", 12000))
                .thenReturn(TossPaymentsClient.Result.PENDING, TossPaymentsClient.Result.REJECTED);

        mvc.perform(confirm(orderId, "12000")).andExpect(flash().attributeExists("paymentError"));
        mvc.perform(borrowerDetail()).andExpect(content().string(containsString("결제 확인</button>")));
        mvc.perform(post("/rental/borrower-list/cancel").with(user(borrower)).with(csrf())
                        .param("rentalId", rentalId.toString())).andExpect(flash().attributeExists("paymentError"));
        mvc.perform(post(paymentUrl("confirm")).with(user(borrower)).with(csrf()))
                .andExpect(flash().attributeExists("paymentError"));
        var order = payments.findById(rentalId).orElseThrow();
        assertThat(order.getOrderId()).isNotEqualTo(orderId);
        assertThat(order.getPaymentKey()).isNull();
        assertThat(rentals.findById(rentalId).orElseThrow().getRentalStatus()).isEqualTo("승인");
        mvc.perform(checkout().with(csrf()).with(user(borrower))).andExpect(status().isOk());
    }

    private void approve() throws Exception {
        mvc.perform(post("/rental/lender-pending/approve").with(user(lender)).with(csrf())
                        .param("rentalId", rentalId.toString())).andExpect(status().is3xxRedirection());
    }

    private MockHttpServletRequestBuilder borrowerDetail() {
        return get("/rental/borrower-list/detail").with(user(borrower)).param("rentalId", rentalId.toString());
    }

    private MockHttpServletRequestBuilder checkout() {
        return post(paymentUrl("checkout")).param("amount", "12000");
    }

    private MockHttpServletRequestBuilder confirm(String orderId, String amount) {
        return post(paymentUrl("confirm")).with(user(borrower)).with(csrf())
                .param("orderId", orderId).param("amount", amount).param("paymentKey", "test-payment");
    }

    private String paymentUrl(String action) {
        return "/rental/payments/" + rentalId + "/" + action;
    }
}
