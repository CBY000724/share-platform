package com.example.project.admin;

import com.example.project.member.repository.MemberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

@SpringBootTest
@Transactional
class AdminPageTests {
    @Autowired WebApplicationContext context;
    @Autowired JdbcTemplate jdbc;
    @Autowired PasswordEncoder passwords;
    @Autowired MemberRepository members;
    MockMvc mvc;
    String adminHash;

    @BeforeEach void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        adminHash = passwords.encode("AdminTest123!");
        jdbc.update("insert into member (username, password_hash, name, email, member_role) values (?, ?, ?, ?, ?)",
                "admin_example", adminHash, "관리자예시", "admin@example.com", "ADMIN");
        jdbc.update("insert into member (username, password_hash, name, email, member_role) values (?, ?, ?, ?, ?)",
                "member_example", passwords.encode("AdminTest123!"), "일반예시", "member@example.com", "MEMBER");
    }

    MockHttpSession login(String username) throws Exception {
        MockHttpSession session = new MockHttpSession();
        mvc.perform(post("/member/login").session(session).with(csrf())
                .param("username", username).param("password", "AdminTest123!"))
                .andExpect(redirectedUrl("/member/me"));
        return session;
    }

    @Test void anonymousAndNormalMembersCannotEnterAdmin() throws Exception {
        mvc.perform(get("/admin")).andExpect(redirectedUrl("/member/login"));
        MockHttpSession session = login("member_example");
        mvc.perform(get("/admin").session(session)).andExpect(status().isForbidden());
        mvc.perform(get("/admin/").session(session)).andExpect(status().isForbidden());
    }

    @Test void databaseAdminCanSearchWithoutExposingPasswordHash() throws Exception {
        MockHttpSession session = login("admin_example");
        mvc.perform(get("/admin").session(session)).andExpect(status().isOk())
                .andExpect(content().string(containsString("관리자예시")))
                .andExpect(content().string(containsString("일반예시")))
                .andExpect(content().string(not(containsString(adminHash))));
        mvc.perform(get("/admin").session(session).param("keyword", "  MEMBER_EXAMPLE  "))
                .andExpect(status().isOk()).andExpect(model().attribute("members", hasSize(1)))
                .andExpect(content().string(not(containsString("admin@example.com"))));
        mvc.perform(get("/admin").session(session).param("keyword", "관리자예시"))
                .andExpect(model().attribute("members", hasSize(1)));
        mvc.perform(get("/admin").session(session).param("keyword", "nobody-matches"))
                .andExpect(content().string(containsString("검색 결과가 없습니다.")));
    }

    @Test void adminCanSeeJoinedRentalDetails() throws Exception {
        Long memberId = jdbc.queryForObject("select id from member where username = ?", Long.class, "member_example");
        jdbc.update("insert into item (title, description, price, member_id) values (?, ?, ?, ?)",
                "관리자조회용텐트", "조회 테스트", 3000, memberId);
        Long itemId = jdbc.queryForObject("select item_id from item where title = ?", Long.class, "관리자조회용텐트");
        jdbc.update("insert into rental (member_id, item_id, requested_at, rental_start_date, rental_end_date, rental_status) "
                + "values (?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, ?)", memberId, itemId, "대기");
        mvc.perform(get("/admin").session(login("admin_example")))
                .andExpect(status().isOk()).andExpect(model().attribute("rentals", hasSize(1)))
                .andExpect(content().string(containsString("관리자조회용텐트")))
                .andExpect(content().string(containsString("member_example")))
                .andExpect(content().string(containsString("대기")));
    }

    @Test void signupCannotChooseAdminRole() throws Exception {
        mvc.perform(post("/member/signup").with(csrf()).param("username", "role_attempt")
                .param("password", "AdminTest123!").param("passwordConfirm", "AdminTest123!").param("name", "새회원")
                .param("email", "new@example.com").param("role", "ADMIN"))
                .andExpect(redirectedUrl("/member/login"));
        assertThat(members.findByUsername("role_attempt").orElseThrow().getRole()).isEqualTo("MEMBER");
        mvc.perform(get("/admin").session(login("role_attempt"))).andExpect(status().isForbidden());
    }

    @Test void legacyNullRoleDefaultsToMember() throws Exception {
        jdbc.update("update member set member_role = null where username = ?", "member_example");
        mvc.perform(get("/admin").session(login("member_example"))).andExpect(status().isForbidden());
        mvc.perform(get("/member/me").session(login("member_example"))).andExpect(status().isOk());
    }
}
