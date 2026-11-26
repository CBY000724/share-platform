package com.example.project.member;

import com.example.project.member.entity.MemberEntity;
import com.example.project.member.repository.MemberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:member-address-test;DB_CLOSE_DELAY=-1",
    "spring.sql.init.mode=never"
})
@Transactional
class MemberAddressTests {
    @Autowired WebApplicationContext context;
    @Autowired MemberRepository repository;
    MockMvc mvc;

    @BeforeEach void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    private MockHttpServletRequestBuilder signup() {
        return post("/member/signup").with(csrf())
                .param("username", "addressuser").param("password", "Password123!")
                .param("passwordConfirm", "Password123!").param("name", "AddressUser")
                .param("email", "address@example.com");
    }

    @Test void signupPageIncludesSearchAndAddressFields() throws Exception {
        mvc.perform(get("/member/signup")).andExpect(status().isOk())
                .andExpect(content().string(containsString("id=\"address-search-button\"")))
                .andExpect(content().string(containsString("name=\"postcode\"")))
                .andExpect(content().string(containsString("name=\"roadAddress\"")))
                .andExpect(content().string(containsString("postcode.v2.js")));
    }

    @Test void missingAddressCannotBeSavedEvenWithoutBrowserChecks() throws Exception {
        mvc.perform(signup()).andExpect(redirectedUrl("/member/signup"))
                .andExpect(flash().attributeExists("error"));
        assertThat(repository.existsByUsername("addressuser")).isFalse();
    }

    @Test void validAddressIsTrimmedAndSavedWithPasswordHash() throws Exception {
        mvc.perform(signup().param("postcode", " 12345 ").param("roadAddress", " 테스트로 10 ")
                        .param("detailAddress", " 101동 202호 "))
                .andExpect(redirectedUrl("/member/login"));
        MemberEntity member = repository.findByUsername("addressuser").orElseThrow();
        assertThat(member.getPostcode()).isEqualTo("12345");
        assertThat(member.getRoadAddress()).isEqualTo("테스트로 10");
        assertThat(member.getDetailAddress()).isEqualTo("101동 202호");
        assertThat(member.getPasswordHash()).isNotEqualTo("Password123!");
    }

    @Test void detailAddressIsOptional() throws Exception {
        mvc.perform(signup().param("postcode", "12345").param("roadAddress", "테스트로 10"))
                .andExpect(redirectedUrl("/member/login"));
        assertThat(repository.findByUsername("addressuser").orElseThrow().getDetailAddress()).isEmpty();
    }

    @Test void invalidPostcodeAndMissingOrLongRoadAddressAreRejected() throws Exception {
        for (String postcode : new String[]{"1234", "123456", "abcde"}) {
            mvc.perform(signup().param("postcode", postcode).param("roadAddress", "테스트로 10"))
                    .andExpect(redirectedUrl("/member/signup")).andExpect(flash().attributeExists("error"));
        }
        for (String road : new String[]{"", "   ", "가".repeat(201)}) {
            mvc.perform(signup().param("postcode", "12345").param("roadAddress", road))
                    .andExpect(redirectedUrl("/member/signup")).andExpect(flash().attributeExists("error"));
        }
        mvc.perform(signup().param("postcode", "12345").param("roadAddress", "테스트로 10")
                        .param("detailAddress", "가".repeat(101)))
                .andExpect(redirectedUrl("/member/signup")).andExpect(flash().attributeExists("error"));
        assertThat(repository.existsByUsername("addressuser")).isFalse();
    }

    @Test void legacyMembersWithoutAddressStillLoad() {
        MemberEntity member = repository.saveAndFlush(new MemberEntity(
                "legacyaddress", "existing-hash", "Legacy", "legacy@example.com"));
        assertThat(repository.findById(member.getId()).orElseThrow().getRoadAddress()).isNull();
    }
}
