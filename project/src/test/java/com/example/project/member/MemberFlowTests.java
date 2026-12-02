package com.example.project.member;

import com.example.project.member.repository.MemberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.sql.init.mode=never")
class MemberFlowTests {
    @Autowired WebApplicationContext context;
    @Autowired MemberRepository repository;
    MockMvc mvc;
    @BeforeEach void setup() {
        repository.deleteAll();
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }
    MockHttpSession session() throws Exception {
        return (MockHttpSession) mvc.perform(get("/member/signup"))
                .andExpect(status().isOk()).andReturn().getRequest().getSession();
    }
    void signup(MockHttpSession session) throws Exception {
        mvc.perform(post("/member/signup").session(session).with(csrf())
                .param("username", "tester").param("password", "password123").param("passwordConfirm", "password123")
                .param("name", "Tester").param("email", "test@example.com")
                .param("postcode", "12345").param("roadAddress", "테스트로 1"))
                .andExpect(redirectedUrl("/member/login"));
    }
    @Test void signupRejectsMismatchedOrMissingPasswordConfirmation() throws Exception {
        mvc.perform(get("/member/signup")).andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("name=\"passwordConfirm\"")))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("한글은 한 글자당"))));
        mvc.perform(post("/member/signup").with(csrf())
                .param("username", "confirmuser").param("password", "password123")
                .param("passwordConfirm", "different123").param("name", "Tester").param("email", "test@example.com")
                .param("postcode", "12345").param("roadAddress", "테스트로 1"))
                .andExpect(redirectedUrl("/member/signup"))
                .andExpect(flash().attribute("error", "비밀번호가 일치하지 않습니다."));
        mvc.perform(post("/member/signup").with(csrf())
                .param("username", "confirmuser").param("password", "password123")
                .param("name", "Tester").param("email", "test@example.com")
                .param("postcode", "12345").param("roadAddress", "테스트로 1"))
                .andExpect(redirectedUrl("/member/signup"))
                .andExpect(flash().attribute("error", "비밀번호가 일치하지 않습니다."));
        assertThat(repository.existsByUsername("confirmuser")).isFalse();
    }

    @Test void passwordVerificationExpiresAndCannotBeReusedForAnotherMember() throws Exception {
        MockHttpSession session = loggedInSession();
        String originalHash = repository.findByUsername("tester").orElseThrow().getPasswordHash();
        mvc.perform(post("/member/me/password/verify").session(session).with(csrf())
                .param("currentPassword", "password123")).andExpect(redirectedUrl("/member/me/password"));
        session.setAttribute("passwordVerifiedAt", System.currentTimeMillis() - 6 * 60 * 1000L);
        mvc.perform(post("/member/me/password").session(session).with(csrf())
                .param("newPassword", "Password456!").param("passwordConfirm", "Password456!"))
                .andExpect(redirectedUrl("/member/me/password/verify"))
                .andExpect(flash().attribute("error", "확인 시간이 만료되었습니다. 현재 비밀번호를 다시 입력해 주세요."));
        assertThat(session.getAttribute("passwordVerifiedHash")).isNull();
        mvc.perform(post("/member/me/password/verify").session(session).with(csrf())
                .param("currentPassword", "password123")).andExpect(redirectedUrl("/member/me/password"));
        session.setAttribute("passwordVerifiedMemberId", -1L);
        mvc.perform(get("/member/me/password").session(session))
                .andExpect(redirectedUrl("/member/me/password/verify"))
                .andExpect(flash().attribute("error", "현재 비밀번호를 먼저 확인해 주세요."));
        assertThat(repository.findByUsername("tester").orElseThrow().getPasswordHash()).isEqualTo(originalHash);
    }

    @Test void signupLoginUpdateAndDelete() throws Exception {
        MockHttpSession session = session();
        signup(session);
        assertThat(repository.findByUsername("tester").orElseThrow().getPasswordHash()).doesNotContain("password123");
        mvc.perform(post("/member/login").session(session).with(csrf())
                .param("username", "tester").param("password", "wrong"))
                .andExpect(redirectedUrl("/member/login?error"));
        mvc.perform(post("/member/login").session(session).with(csrf())
                .param("username", "tester").param("password", "password123"))
                .andExpect(redirectedUrl("/"));
        // 실제 쿠키를 사용하는 세션 ID 갱신은 별도 HTTP 통합 테스트에서 확인합니다.
        assertThat(session.getAttribute("SPRING_SECURITY_CONTEXT")).isNotNull();
        mvc.perform(get("/member/me").session(session)).andExpect(status().isOk()).andExpect(view().name("member/me"));
        mvc.perform(get("/member/me/edit").session(session)).andExpect(status().isOk());
        mvc.perform(post("/member/me/edit").session(session).with(csrf())
                .param("name", "Updated").param("email", "new@example.com")).andExpect(redirectedUrl("/member/me"));
        assertThat(repository.findByUsername("tester").orElseThrow().getName()).isEqualTo("Updated");
        assertThat(repository.findByUsername("tester").orElseThrow().getEmail()).isEqualTo("test@example.com");
        mvc.perform(post("/member/me/delete").session(session).with(csrf()).param("password", "wrong"))
                .andExpect(flash().attributeExists("error"));
        assertThat(repository.count()).isEqualTo(1);
        mvc.perform(post("/member/me/delete").session(session).with(csrf()).param("password", "password123"))
                .andExpect(redirectedUrl("/member/login"));
        assertThat(repository.count()).isZero();
        assertThat(session.isInvalid()).isTrue();
    }
    @Test void rejectsDuplicateInvalidAndUnauthorizedRequests() throws Exception {
        mvc.perform(get("/member/me")).andExpect(redirectedUrl("/member/login"));
        mvc.perform(get("/member/me/edit")).andExpect(redirectedUrl("/member/login"));
        MockHttpSession session = session();
        mvc.perform(post("/member/signup").session(session).with(csrf().useInvalidToken())
                .param("username", "tester").param("password", "password123").param("passwordConfirm", "password123").param("name", "Tester").param("email", "test@example.com")
                .param("postcode", "12345").param("roadAddress", "테스트로 1"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/member/signup").session(session).with(csrf())
                .param("username", "tester").param("password", "password123").param("passwordConfirm", "password123").param("name", "Tester").param("email", "invalid"))
                .andExpect(redirectedUrl("/member/signup")).andExpect(flash().attributeExists("error"));
        assertThat(repository.count()).isZero();
        signup(session);
        mvc.perform(post("/member/signup").session(session).with(csrf())
                .param("username", "tester").param("password", "password123").param("passwordConfirm", "password123").param("name", "Tester").param("email", "test@example.com")
                .param("postcode", "12345").param("roadAddress", "테스트로 1"))
                .andExpect(redirectedUrl("/member/signup")).andExpect(flash().attributeExists("error"));
        mvc.perform(post("/member/me/edit").session(session).with(csrf())
                .param("name", "Intruder").param("email", "new@example.com"))
                .andExpect(redirectedUrl("/member/login"));
        assertThat(repository.findByUsername("tester").orElseThrow().getName()).isEqualTo("Tester");
    }

    MockHttpSession loggedInSession() throws Exception {
        MockHttpSession session = session();
        signup(session);
        mvc.perform(post("/member/login").session(session).with(csrf())
                .param("username", "tester").param("password", "password123"))
                .andExpect(redirectedUrl("/"));
        return session;
    }

    byte[] png(int width, int height) throws Exception {
        var output = new java.io.ByteArrayOutputStream();
        javax.imageio.ImageIO.write(new java.awt.image.BufferedImage(width, height,
                java.awt.image.BufferedImage.TYPE_INT_RGB), "png", output);
        return output.toByteArray();
    }

    @Test void joinedDateAndProfileImageLifecycle() throws Exception {
        MockHttpSession session = loggedInSession();
        var member = repository.findByUsername("tester").orElseThrow();
        assertThat(member.getJoinedAt()).isNotNull();
        var joinedAt = member.getJoinedAt();
        mvc.perform(get("/member/me").session(session)).andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("가입일")));
        mvc.perform(get("/member/me/profile-image").session(session)).andExpect(status().isNotFound());

        var image = new org.springframework.mock.web.MockMultipartFile("image", "profile.png", "image/png", png(800, 400));
        mvc.perform(multipart("/member/me/profile-image").file(image).session(session).with(csrf()))
                .andExpect(redirectedUrl("/member/me")).andExpect(flash().attributeExists("message"));
        byte[] stored = repository.findById(member.getId()).orElseThrow().getProfileImage();
        var decoded = javax.imageio.ImageIO.read(new java.io.ByteArrayInputStream(stored));
        assertThat(decoded.getWidth()).isEqualTo(512);
        assertThat(decoded.getHeight()).isEqualTo(256);
        mvc.perform(get("/member/me/profile-image").session(session))
                .andExpect(status().isOk()).andExpect(content().contentType("image/png"))
                .andExpect(header().string("Cache-Control", "no-store")).andExpect(content().bytes(stored));
        mvc.perform(get("/member/me").session(session)).andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("alt=\"내 프로필 이미지\"")));

        var replacement = new org.springframework.mock.web.MockMultipartFile("image", "new.png", "image/png", png(20, 10));
        mvc.perform(multipart("/member/me/profile-image").file(replacement).session(session).with(csrf()))
                .andExpect(redirectedUrl("/member/me"));
        assertThat(repository.findById(member.getId()).orElseThrow().getProfileImage()).isNotEqualTo(stored);
        mvc.perform(post("/member/me/profile-image/delete").session(session).with(csrf()))
                .andExpect(redirectedUrl("/member/me"));
        var updated = repository.findById(member.getId()).orElseThrow();
        assertThat(updated.getProfileImage()).isNull();
        assertThat(updated.getJoinedAt()).isEqualTo(joinedAt);
        mvc.perform(get("/member/me/profile-image").session(session)).andExpect(status().isNotFound());
    }

    @Test void profileImageRejectsInvalidFilesAndUnauthorizedRequests() throws Exception {
        MockHttpSession session = loggedInSession();
        var valid = new org.springframework.mock.web.MockMultipartFile("image", "ok.png", "image/png", png(10, 10));
        mvc.perform(multipart("/member/me/profile-image").file(valid).session(session).with(csrf().useInvalidToken()))
                .andExpect(status().isForbidden());
        MockHttpSession guest = session();
        mvc.perform(multipart("/member/me/profile-image").file(valid).session(guest).with(csrf()))
                .andExpect(redirectedUrl("/member/login"));
        mvc.perform(get("/member/me/profile-image").session(guest)).andExpect(redirectedUrl("/member/login"));
        mvc.perform(post("/member/me/profile-image/delete").session(guest).with(csrf()))
                .andExpect(redirectedUrl("/member/login"));

        var bad = new org.springframework.mock.web.MockMultipartFile("image", "fake.png", "image/png", "not an image".getBytes());
        var empty = new org.springframework.mock.web.MockMultipartFile("image", new byte[0]);
        var large = new org.springframework.mock.web.MockMultipartFile("image", new byte[2 * 1024 * 1024 + 1]);
        var wide = new org.springframework.mock.web.MockMultipartFile("image", "wide.png", "image/png", png(4097, 1));
        for (var file : new org.springframework.mock.web.MockMultipartFile[] { bad, empty, large, wide }) {
            mvc.perform(multipart("/member/me/profile-image").file(file).session(session).with(csrf()))
                    .andExpect(redirectedUrl("/member/me")).andExpect(flash().attributeExists("error"));
        }
        assertThat(repository.findByUsername("tester").orElseThrow().getProfileImage()).isNull();
    }

    @Test void legacyMemberWithoutJoinedDateCanOpenMypage() throws Exception {
        MockHttpSession session = loggedInSession();
        var jdbc = new org.springframework.jdbc.core.JdbcTemplate(context.getBean(javax.sql.DataSource.class));
        jdbc.update("update member set joined_at = null where username = ?", "tester");
        mvc.perform(get("/member/me").session(session)).andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("기록 없음")));
    }

    @Test void bcryptMemberCanLoginAndLogoutUsesSecurity() throws Exception {
        MockHttpSession session = loggedInSession();
        mvc.perform(get("/member/me").session(session)).andExpect(status().isOk());
        mvc.perform(post("/member/logout").session(session)).andExpect(status().isForbidden());
        mvc.perform(post("/member/logout").session(session).with(csrf()))
                .andExpect(redirectedUrl("/member/login?logout"));
        assertThat(session.isInvalid()).isTrue();
    }

    @Test void missingCsrfIsRejectedAndOtherTeamRoutesKeepTheirBehavior() throws Exception {
        mvc.perform(post("/member/signup").param("username", "tester").param("password", "password123").param("passwordConfirm", "password123")
                .param("name", "Tester").param("email", "test@example.com")
                .param("postcode", "12345").param("roadAddress", "테스트로 1"))
                .andExpect(status().isForbidden());
        mvc.perform(get("/member/login")).andExpect(status().isOk());
        mvc.perform(get("/css/common/common.css")).andExpect(status().isOk());
        // 다른 파트의 미구현 주소는 로그인 화면으로 보내지 않고 기존처럼 404입니다.
        mvc.perform(get("/item/not-implemented")).andExpect(status().isNotFound());
    }

    @Test void newAccountsUseBcryptAndRejectPasswordsBeyondByteLimit() throws Exception {
        MockHttpSession session = session();
        signup(session);
        String storedHash = repository.findByUsername("tester").orElseThrow().getPasswordHash();
        assertThat(storedHash).startsWith("$2");
        mvc.perform(post("/member/signup").session(session).with(csrf())
                .param("username", "longpass").param("password", "가".repeat(25)).param("passwordConfirm", "가".repeat(25))
                .param("name", "Tester").param("email", "test@example.com")
                .param("postcode", "12345").param("roadAddress", "테스트로 1"))
                .andExpect(redirectedUrl("/member/signup")).andExpect(flash().attributeExists("error"));
        assertThat(repository.existsByUsername("longpass")).isFalse();
    }

    @Test
    void myReviewPageShowsEmptyReviewMessage() throws Exception {
        repository.saveAndFlush(new com.example.project.member.entity.MemberEntity("tester", "hash", "Tester", "test@example.com"));
        mvc.perform(get("/reviews/my").with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("tester")))
                .andExpect(status().isOk())
                .andExpect(model().attribute("reviews", org.hamcrest.Matchers.empty()))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("아직 작성한 후기가 없어요")));
    }

    @Test
    @org.springframework.transaction.annotation.Transactional
    void myReviewPageJoinsItemAndOnlyShowsLoggedInMembersReviews() throws Exception {
        repository.saveAndFlush(new com.example.project.member.entity.MemberEntity("tester", "hash", "Tester", "test@example.com"));
        Long myId = repository.findByUsername("tester").orElseThrow().getId();
        var jdbc = new org.springframework.jdbc.core.JdbcTemplate(context.getBean(javax.sql.DataSource.class));
        // 연결 조회 검증에 필요한 데이터만 테스트 DB에 준비합니다. 테스트 후 자동 롤백합니다.
        jdbc.update("insert into member (username, password_hash, name, email) values (?, ?, ?, ?)",
                "other", "unused-test-hash", "Other", "other@example.com");
        Long otherId = jdbc.queryForObject("select id from member where username = ?", Long.class, "other");
        jdbc.update("insert into item (title, description, price, member_id) values (?, ?, ?, ?)",
                "테스트 대여 물품", "조회용 물품", 1000, otherId);
        Long itemId = jdbc.queryForObject("select item_id from item where title = ?", Long.class, "테스트 대여 물품");
        // 대여 한 건에 후기 한 개라는 현재 DB 제약에 맞춰 대여 기록을 각각 만듭니다.
        Long[] authors = {myId, otherId, myId};
        String[] contents = {"먼저 작성한 내 리뷰", "다른 회원의 비공개 확인용 리뷰", "최근 리뷰 <script>alert(1)</script>"};
        int[] ratings = {4, 2, 5};
        for (int i = 0; i < authors.length; i++) {
            jdbc.update("insert into rental (member_id, item_id, requested_at, rental_start_date, rental_end_date, rental_status) "
                    + "values (?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, ?)", authors[i], itemId, "반납");
            Long rentalId = jdbc.queryForObject("select max(rental_id) from rental where item_id = ?", Long.class, itemId);
            jdbc.update("insert into review (member_id, item_id, rental_id, content, rating) values (?, ?, ?, ?, ?)",
                    authors[i], itemId, rentalId, contents[i], ratings[i]);
        }

        var result = mvc.perform(get("/reviews/my").with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("tester")).param("memberId", otherId.toString()))
                .andExpect(status().isOk())
                .andExpect(model().attribute("reviews", org.hamcrest.Matchers.hasSize(2)))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("테스트 대여 물품")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("평점 5 / 5")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("후기 상세 보기")))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("다른 회원의 비공개 확인용 리뷰"))))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("<script>alert(1)</script>"))))
                .andReturn();
        java.util.List<?> reviews = (java.util.List<?>) result.getModelAndView().getModel().get("reviews");
        var first = (com.example.project.review.dto.ReviewResponse) reviews.get(0);
        assertThat(first.getContent()).startsWith("최근 리뷰");
        assertThat(first.getItemTitle()).isEqualTo("테스트 대여 물품");
    }
}
