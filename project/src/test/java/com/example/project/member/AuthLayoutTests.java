package com.example.project.member;

import com.example.project.member.entity.MemberEntity;
import com.example.project.member.repository.MemberRepository;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup;

@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:auth-layout-test;DB_CLOSE_DELAY=-1", "spring.sql.init.mode=never"})
@Transactional
class AuthLayoutTests {
    @Autowired WebApplicationContext context;
    @Autowired MemberRepository members;

    @Test void passwordScreensKeepVerificationAndChangeFlow() throws Exception {
        MockMvc mvc=webAppContextSetup(context).apply(springSecurity()).build();
        var encoder=context.getBean(org.springframework.security.crypto.password.PasswordEncoder.class);
        members.saveAndFlush(new MemberEntity("passwordlayout", encoder.encode("Current123!"), "비밀번호회원", "passwordlayout@example.com"));
        var first=mvc.perform(get("/member/me/password/verify").with(user("passwordlayout")))
                .andExpect(status().isOk()).andReturn();
        String verify=first.getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertThat(verify).contains("auth-page", "site-header", "name=\"currentPassword\"", "비밀번호회원");
        assertThat(verify).doesNotContain("container container-sm card");
        var session=(org.springframework.mock.web.MockHttpSession)first.getRequest().getSession();
        mvc.perform(post("/member/me/password/verify").session(session).with(user("passwordlayout")).with(csrf())
                        .param("currentPassword", "Current123!"))
                .andExpect(redirectedUrl("/member/me/password"));
        String change=mvc.perform(get("/member/me/password").session(session).with(user("passwordlayout")))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertThat(change).contains("auth-page", "site-header", "name=\"newPassword\"", "name=\"passwordConfirm\"", "비밀번호회원");
        assertThat(change).doesNotContain("container container-sm card");
        mvc.perform(post("/member/me/password").session(session).with(user("passwordlayout")).with(csrf())
                        .param("newPassword", "Changed123!").param("passwordConfirm", "Changed123!"))
                .andExpect(redirectedUrl("/member/login"));
        assertThat(encoder.matches("Changed123!", members.findByUsername("passwordlayout").orElseThrow().getPasswordHash())).isTrue();
    }

    @Test void layoutsKeepFormsAndCommonHeaderConnected() throws Exception {
        MockMvc mvc=webAppContextSetup(context).apply(springSecurity()).build();
        members.saveAndFlush(new MemberEntity("layoutuser", "hash", "회원이름", "layout@example.com"));
        for (String screen : new String[]{"login", "signup", "edit"}) {
            String path=screen.equals("edit") ? "/member/me/edit" : "/member/"+screen;
            var request=get(path);
            if (screen.equals("edit")) request.with(user("layoutuser"));
            String html=mvc.perform(request).andExpect(status().isOk()).andReturn()
                    .getResponse().getContentAsString(StandardCharsets.UTF_8);
            assertThat(html).contains("auth-page", "/css/member/auth-layout.css", "site-header", "name=\"_csrf\"");
            assertThat(html).doesNotContain("container container-sm card");
            if (screen.equals("signup")) {
                for (String id : new String[]{"signup-form", "username", "username-check-button", "password", "password-confirm", "password-rules", "postcode", "road-address", "detail-address", "address-search-button"}) {
                    assertThat(html).contains("id=\""+id+"\"");
                }
            }
            if (screen.equals("edit")) assertThat(html).contains("layoutuser", "layout@example.com", "회원이름", "마이페이지");
            Files.writeString(Path.of("build/auth-"+screen+"-preview.html"), html);
        }
        mvc.perform(post("/member/me/edit").param("name", "바꾼이름").with(user("layoutuser")).with(csrf()))
                .andExpect(redirectedUrl("/member/me"));
        assertThat(members.findByUsername("layoutuser").orElseThrow().getName()).isEqualTo("바꾼이름");
    }
}
