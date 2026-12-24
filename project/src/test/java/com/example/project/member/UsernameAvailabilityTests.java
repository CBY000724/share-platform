package com.example.project.member;

import com.example.project.member.entity.MemberEntity;
import com.example.project.member.repository.MemberRepository;
import com.example.project.member.service.MemberService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:username-availability-test;DB_CLOSE_DELAY=-1",
    "spring.sql.init.mode=never"
})
@Transactional
class UsernameAvailabilityTests {
    @Autowired WebApplicationContext context;
    @Autowired MemberRepository repository;
    @Autowired MemberService service;
    MockMvc mvc;
    static final String URL = "/api/members/username-availability";

    @BeforeEach void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test void anonymousCanCheckUnusedUsernameWithoutChangingDatabase() throws Exception {
        long count = repository.count();
        mvc.perform(get(URL).param("username", "newuser_123"))
                .andExpect(status().isOk()).andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(header().string("Cache-Control", containsString("no-store")))
                .andExpect(jsonPath("$.available").value(true))
                .andExpect(jsonPath("$.message").value("사용 가능한 아이디입니다."));
        assertThat(repository.count()).isEqualTo(count);
    }

    @Test void duplicateResponseDoesNotExposeMemberInformation() throws Exception {
        repository.saveAndFlush(new MemberEntity("takenuser", "secret-hash", "Private Name", "private@example.com"));
        mvc.perform(get(URL).param("username", "takenuser"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.available").value(false))
                .andExpect(jsonPath("$.message").value("이미 사용 중인 아이디입니다."))
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andExpect(jsonPath("$.email").doesNotExist());
    }

    @Test void invalidOrMissingUsernameReturnsBadRequestJson() throws Exception {
        for (String username : new String[]{"", "abc", "a".repeat(41), "test user", "test-user", "한글아이디"}) {
            mvc.perform(get(URL).param("username", username))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.available").value(false))
                    .andExpect(jsonPath("$.message").value("아이디는 영문, 숫자, 밑줄로 4~40자 입력하세요."));
        }
        mvc.perform(get(URL)).andExpect(status().isBadRequest());
    }

    @Test void signupRechecksDuplicateEvenAfterAvailabilityWasTrue() throws Exception {
        mvc.perform(get(URL).param("username", "newuser"))
                .andExpect(jsonPath("$.available").value(true));
        var form = new com.example.project.member.dto.MemberSignupDto();
        form.setUsername("newuser");
        form.setPassword("Password123!");
        form.setPasswordConfirm("Password123!");
        form.setName("First");
        form.setEmail("first@example.com");
        form.setAddressBcode("2823710100");
        form.setPostcode("21357");
        form.setRoadAddress("인천광역시 부평구 길주남로10번길 21");
        service.signup(form);
        mvc.perform(post("/member/signup").with(csrf()).param("username", "newuser")
                .param("password", "Password456!").param("passwordConfirm", "Password456!")
                .param("name", "Second").param("email", "second@example.com")
                .param("addressBcode", "2823710100")
                .param("postcode", "21357").param("roadAddress", "인천광역시 부평구 길주남로10번길 21"))
                .andExpect(redirectedUrl("/member/signup"))
                .andExpect(flash().attribute("error", "이미 사용 중인 아이디입니다."));
        assertThat(repository.findByUsername("newuser").orElseThrow().getEmail()).isEqualTo("first@example.com");
    }

    @Test void signupRejectsMissingOrOtherDistrictCodeWithoutSaving() throws Exception {
        long count = repository.count();
        for (String code : new String[]{"", "2823710200"}) {
            mvc.perform(post("/member/signup").with(csrf())
                    .param("username", "outsideuser")
                    .param("password", "Password123!").param("passwordConfirm", "Password123!")
                    .param("name", "지역검사").param("email", "region@example.com")
                    .param("postcode", "21357")
                    .param("roadAddress", "인천광역시 부평구 길주남로10번길 21")
                    .param("addressBcode", code))
                    .andExpect(redirectedUrl("/member/signup"))
                    .andExpect(flash().attribute("error",
                            "현재는 인천광역시 부평구 부평동 주소로만 가입할 수 있습니다."));
        }
        assertThat(repository.count()).isEqualTo(count);
    }

    @Test void availabilityEndpointOnlyAcceptsGet() throws Exception {
        mvc.perform(post(URL).with(csrf()).param("username", "newuser"))
                .andExpect(status().isMethodNotAllowed());
    }
}
