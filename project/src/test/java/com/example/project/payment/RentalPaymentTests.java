package com.example.project.payment;

// 테스트용 물품을 생성하고 승인 후 가격을 수정할 때 사용합니다.
import com.example.project.item.entity.ItemEntity;
import com.example.project.item.repository.ItemRepository;
// 소유자와 대여자를 각각 테스트 DB에 저장합니다.
import com.example.project.member.entity.MemberEntity;
import com.example.project.member.repository.MemberRepository;
// 주문과 대여의 실제 저장 상태를 확인하며, 토스 호출은 아래에서 모의 객체로 바꿉니다.
import com.example.project.payment.repository.RentalPaymentRepository;
import com.example.project.payment.service.TossPaymentsClient;
import com.example.project.rental.entity.RentalEntity;
import com.example.project.rental.repository.RentalRepository;
// 테스트별 준비 메서드와 테스트 메서드를 표시합니다.
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
// 스프링 빈을 주입받고 애플리케이션 컨텍스트를 테스트 설정으로 띄웁니다.
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
// 실제 토스 클라이언트 빈을 모의 객체로 교체합니다.
import org.springframework.test.context.bean.override.mockito.MockitoBean;
// 포트를 열지 않고 컨트롤러 요청과 Thymeleaf 응답을 검사합니다.
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.web.context.WebApplicationContext;

// 미래 대여 일정을 만들고 테스트마다 고유한 사용자 이름을 생성합니다.
import java.time.LocalDate;
import java.util.UUID;

// DB에 저장된 값과 화면에 렌더링된 문구를 검사합니다.
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
// 토스 응답을 설정하고 승인 API를 몇 번 호출했는지 확인합니다.
import static org.mockito.Mockito.*;
// 로그인 사용자와 CSRF 토큰을 요청에 넣고, 실제 보안 설정을 테스트에 연결합니다.
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
// 테스트 HTTP 요청을 만들고 상태 코드, HTML, JSON, 플래시 메시지를 확인합니다.
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup;

// 실제 데이터 파일 대신 이 클래스 전용 메모리 DB를 쓰고 예시 데이터 자동 등록은 끕니다.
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

    // 테스트마다 소유자, 대여자, 1일 대여료 12,000원인 물품, 3일(양 끝 날짜 포함)짜리 대기 신청 한 건을 준비합니다.
    // 예: start ~ start+2일 → 3일 × 12,000원 = 총 36,000원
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
        // start ~ start.plusDays(2): 양 끝 날짜 포함 기준 3일 (총 대여 금액 = 12,000 × 3 = 36,000원)
        rentalId = rentals.save(new RentalEntity(borrowerMember, item, start, start.plusDays(2), "대여 신청")).getId();
        when(toss.isConfigured()).thenReturn(true);
        when(toss.getClientKey()).thenReturn("test_gck_fixture");
    }

    // 승인 전에는 예상 총액(36,000원)만 보이고 결제 버튼이 없으며, 승인 후에는 확정 총액으로 결제가 진행되는지 확인합니다.
    @Test void ownerApprovalShowsPaymentAndVerifiedPaymentStartsRentalOnce() throws Exception {
        mvc.perform(borrowerDetail()).andExpect(status().isOk())
                .andExpect(content().string(not(containsString("결제하기"))))
                .andExpect(content().string(containsString("예상 대여 금액")))
                .andExpect(content().string(containsString("36,000원")));
        approve();
        var order = payments.findById(rentalId).orElseThrow();
        assertThat(order.getAmount()).isEqualTo(36000);
        // 승인 뒤 물품 1일 대여료를 20,000원으로 바꿔도 기존 결제 주문에는 승인 당시 총액(36,000원)이 남아 있어야 합니다.
        var item = items.findById(itemId).orElseThrow();
        item.update(item.getTitle(), item.getDescription(), 20000);
        items.save(item);

        mvc.perform(get("/rental/lender-list").with(user(lender))).andExpect(status().isOk())
                .andExpect(content().string(containsString("결제 요청")))
                .andExpect(content().string(containsString("36,000원 (12,000원x3일)")))
                .andExpect(content().string(not(containsString("대여 시작</button>"))));
        mvc.perform(get("/rental/lender-list/detail").with(user(lender)).param("rentalId", rentalId.toString()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("3일")))
                .andExpect(content().string(containsString("36,000원")));
        mvc.perform(get("/rental/borrower-list").with(user(borrower))).andExpect(status().isOk())
                .andExpect(content().string(containsString("결제 대기")))
                .andExpect(content().string(containsString("36,000원 (12,000원x3일)")))
                .andExpect(content().string(containsString("#payment")));
        mvc.perform(borrowerDetail()).andExpect(status().isOk())
                .andExpect(content().string(containsString("결제 전 확인해 주세요")))
                .andExpect(content().string(containsString("36,000원")));
        mvc.perform(checkout().with(csrf()).with(user(borrower)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.amount").value(36000));
        // 토스 인증 성공 GET이 확인 폼을 보여주는 동안에는 대여 상태가 승인에 머물러야 합니다.
        mvc.perform(get(paymentUrl("success")).with(user(borrower)).param("orderId", order.getOrderId())
                        .param("paymentKey", "test-payment").param("amount", "36000"))
                .andExpect(status().isOk()).andExpect(view().name("payment/confirm"));
        assertThat(rentals.findById(rentalId).orElseThrow().getRentalStatus()).isEqualTo("승인");

        // 같은 확인 요청을 두 번 보내더라도 PG 승인은 한 번만 호출되고 대여가 시작되는지 검증합니다.
        when(toss.confirm(order.getOrderId(), "test-payment", 36000)).thenReturn(TossPaymentsClient.Result.PAID);
        mvc.perform(confirm(order.getOrderId(), "36000")).andExpect(status().is3xxRedirection());
        mvc.perform(confirm(order.getOrderId(), "36000")).andExpect(status().is3xxRedirection());
        verify(toss, times(1)).confirm(order.getOrderId(), "test-payment", 36000);
        assertThat(payments.findById(rentalId).orElseThrow().getPaidAt()).isNotNull();
        assertThat(rentals.findById(rentalId).orElseThrow().getRentalStatus()).isEqualTo("대여중");
        mvc.perform(borrowerDetail()).andExpect(content().string(containsString("결제 완료 금액")));
        mvc.perform(get("/rental/lender-list/detail").with(user(lender)).param("rentalId", rentalId.toString()))
                .andExpect(content().string(containsString("결제 완료 금액")));
        // 결제로 대여를 시작한 뒤에도 소유자 반납과 대여자 후기 작성 흐름이 이어지는지 확인합니다.
        mvc.perform(post("/rental/lender-pending/approved/return-rental").with(user(lender)).with(csrf())
                        .param("rentalId", rentalId.toString())).andExpect(status().is3xxRedirection());
        mvc.perform(borrowerDetail()).andExpect(content().string(containsString("후기 작성")));
    }

    // 승인 전, 신청자가 아닌 사람, CSRF 누락, 금액 불일치가 결제로 이어지지 않는지 검증합니다.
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

    // 결제 준비 JSON에는 SDK 초기화용 공개 키가 있고 서버용 시크릿 키 필드는 없는지 검사합니다.
    @Test void checkoutProvidesThePublicKeyWithoutExposingTheSecret() throws Exception {
        approve();
        mvc.perform(checkout().with(csrf()).with(user(borrower)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clientKey").value("test_gck_fixture"))
                .andExpect(jsonPath("$.secretKey").doesNotExist());
    }

    // 첫 확인은 보류하고 두 번째 확인에서 실패가 확정되는 응답을 모의합니다.
    @Test void uncertainPaymentCanBeRecheckedAndARejectedAttemptGetsANewOrder() throws Exception {
        approve();
        String orderId = payments.findById(rentalId).orElseThrow().getOrderId();
        when(toss.confirm(orderId, "test-payment", 36000))
                .thenReturn(TossPaymentsClient.Result.PENDING, TossPaymentsClient.Result.REJECTED);

        // 보류 중에는 새로 결제하지 않고 같은 주문을 확인하며, 대여 취소는 보류되어야 합니다.
        mvc.perform(confirm(orderId, "36000")).andExpect(flash().attributeExists("paymentError"));
        mvc.perform(borrowerDetail()).andExpect(content().string(containsString("결제 확인</button>")));
        mvc.perform(post("/rental/borrower-list/cancel").with(user(borrower)).with(csrf())
                        .param("rentalId", rentalId.toString())).andExpect(flash().attributeExists("paymentError"));
        mvc.perform(post(paymentUrl("confirm")).with(user(borrower)).with(csrf()))
                .andExpect(flash().attributeExists("paymentError"));
        // 실패 확정 뒤에는 승인 상태가 유지되고 새 주문번호로 다시 결제를 준비할 수 있어야 합니다.
        var order = payments.findById(rentalId).orElseThrow();
        assertThat(order.getOrderId()).isNotEqualTo(orderId);
        assertThat(order.getPaymentKey()).isNull();
        assertThat(rentals.findById(rentalId).orElseThrow().getRentalStatus()).isEqualTo("승인");
        mvc.perform(checkout().with(csrf()).with(user(borrower))).andExpect(status().isOk());
    }

    // 소유자 계정으로 실제 승인 처리 경로를 호출해 테스트 주문을 준비합니다.
    private void approve() throws Exception {
        mvc.perform(post("/rental/lender-pending/approve").with(user(lender)).with(csrf())
                        .param("rentalId", rentalId.toString())).andExpect(status().is3xxRedirection());
    }

    // 대여자 계정으로 현재 신청의 상세 화면을 요청합니다.
    private MockHttpServletRequestBuilder borrowerDetail() {
        return get("/rental/borrower-list/detail").with(user(borrower)).param("rentalId", rentalId.toString());
    }

    // 팝업에서 확인한 36,000원(12,000원 × 3일)이 들어 있는 결제 준비 요청입니다. 계정과 CSRF는 각 테스트에서 설정합니다.
    private MockHttpServletRequestBuilder checkout() {
        return post(paymentUrl("checkout")).param("amount", "36000");
    }

    // 토스 인증 뒤 주문번호, 결제 키, 금액을 POST하는 요청을 만듭니다.
    private MockHttpServletRequestBuilder confirm(String orderId, String amount) {
        return post(paymentUrl("confirm")).with(user(borrower)).with(csrf())
                .param("orderId", orderId).param("amount", amount).param("paymentKey", "test-payment");
    }

    // 같은 신청의 checkout, success, confirm 주소를 조합합니다.
    private String paymentUrl(String action) {
        return "/rental/payments/" + rentalId + "/" + action;
    }
}
