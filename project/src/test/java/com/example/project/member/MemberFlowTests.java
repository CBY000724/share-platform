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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
class MemberFlowTests {
    @Autowired WebApplicationContext context;
    @Autowired MemberRepository repository;
    MockMvc mvc;
    @BeforeEach void setup() {
        repository.deleteAll();
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }
    MockHttpSession session() throws Exception {
        return (MockHttpSession) mvc.perform(get("/member/signup"))
                .andExpect(status().isOk()).andReturn().getRequest().getSession();
    }
    String token(MockHttpSession session) { return (String) session.getAttribute("csrfToken"); }
    void signup(MockHttpSession session) throws Exception {
        mvc.perform(post("/member/signup").session(session).param("csrfToken", token(session))
                .param("username", "tester").param("password", "password123")
                .param("name", "Tester").param("email", "test@example.com"))
                .andExpect(redirectedUrl("/member/login"));
    }
    @Test void signupLoginUpdateAndDelete() throws Exception {
        MockHttpSession session = session();
        signup(session);
        assertThat(repository.findByUsername("tester").orElseThrow().getPasswordHash()).doesNotContain("password123");
        mvc.perform(post("/member/login").session(session).param("csrfToken", token(session))
                .param("username", "tester").param("password", "wrong"))
                .andExpect(redirectedUrl("/member/login")).andExpect(flash().attributeExists("error"));
        String oldSessionId = session.getId();
        mvc.perform(post("/member/login").session(session).param("csrfToken", token(session))
                .param("username", "tester").param("password", "password123"))
                .andExpect(redirectedUrl("/member/me"));
        assertThat(session.getId()).isNotEqualTo(oldSessionId);
        mvc.perform(get("/member/me").session(session)).andExpect(status().isOk()).andExpect(view().name("member/me"));
        mvc.perform(get("/member/me/edit").session(session)).andExpect(status().isOk());
        mvc.perform(post("/member/me/edit").session(session).param("csrfToken", token(session))
                .param("name", "Updated").param("email", "new@example.com")).andExpect(redirectedUrl("/member/me"));
        assertThat(repository.findByUsername("tester").orElseThrow().getName()).isEqualTo("Updated");
        mvc.perform(post("/member/me/delete").session(session).param("csrfToken", token(session)).param("password", "wrong"))
                .andExpect(flash().attributeExists("error"));
        assertThat(repository.count()).isEqualTo(1);
        mvc.perform(post("/member/me/delete").session(session).param("csrfToken", token(session)).param("password", "password123"))
                .andExpect(redirectedUrl("/member/login"));
        assertThat(repository.count()).isZero();
        assertThat(session.isInvalid()).isTrue();
    }
    @Test void rejectsDuplicateInvalidAndUnauthorizedRequests() throws Exception {
        mvc.perform(get("/member/me")).andExpect(redirectedUrl("/member/login"));
        mvc.perform(get("/member/me/edit")).andExpect(redirectedUrl("/member/login"));
        MockHttpSession session = session();
        mvc.perform(post("/member/signup").session(session).param("csrfToken", "invalid")
                .param("username", "tester").param("password", "password123").param("name", "Tester").param("email", "test@example.com"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/member/signup").session(session).param("csrfToken", token(session))
                .param("username", "tester").param("password", "password123").param("name", "Tester").param("email", "invalid"))
                .andExpect(redirectedUrl("/member/signup")).andExpect(flash().attributeExists("error"));
        assertThat(repository.count()).isZero();
        signup(session);
        mvc.perform(post("/member/signup").session(session).param("csrfToken", token(session))
                .param("username", "tester").param("password", "password123").param("name", "Tester").param("email", "test@example.com"))
                .andExpect(redirectedUrl("/member/signup")).andExpect(flash().attributeExists("error"));
        mvc.perform(post("/member/me/edit").session(session).param("csrfToken", token(session))
                .param("name", "Intruder").param("email", "new@example.com"))
                .andExpect(redirectedUrl("/member/login"));
        assertThat(repository.findByUsername("tester").orElseThrow().getName()).isEqualTo("Tester");
    }
}
