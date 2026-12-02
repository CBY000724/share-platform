package com.example.project.member;

import com.example.project.member.entity.MemberEntity;
import com.example.project.member.repository.MemberRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup;

@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:mypage-rental-test;DB_CLOSE_DELAY=-1", "spring.sql.init.mode=never"})
@Transactional
class MypageRentalPageTests {
    @Autowired WebApplicationContext context;
    @Autowired MemberRepository members;

    @Test void mypageRendersOnlyTheSelectedTabWithoutMenuJavascript() throws Exception {
        MockMvc mvc = webAppContextSetup(context).apply(springSecurity()).build();
        members.saveAndFlush(new MemberEntity("infopageuser", "hash", "정보회원", "info@example.com"));
        mvc.perform(get("/member/me").param("tab", "reviews").with(user("infopageuser")))
                .andExpect(redirectedUrl("/reviews/my"));
        String reviews = mvc.perform(get("/reviews/my").with(user("infopageuser")))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertThat(reviews).contains("mypage-sidebar", "profile-image-modal", "아직 작성한 후기가 없어요");
        assertThat(reviews).doesNotContain("내 후기 전체 보기", "/js/member/mypage.js");
        String publicReviews = mvc.perform(get("/reviews"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertThat(publicReviews).doesNotContain("mypage-sidebar", "profile-image-modal");
        for (String tab : new String[]{"profile", "unknown"}) {
            String selected = tab.equals("unknown") ? "profile" : tab;
            String html = mvc.perform(get("/member/me").param("tab", tab).with(user("infopageuser")))
                    .andExpect(status().isOk())
                    .andReturn().getResponse().getContentAsString();
            assertThat(html).contains("id=\"" + selected + "\"");
            assertThat(html).doesNotContain("/js/member/mypage.js");
            for (String other : new String[]{"profile", "reviews", "favorites"}) {
                if (!other.equals(selected)) assertThat(html).doesNotContain("id=\"" + other + "\"");
            }
        }
    }

    @Test void rentalPagesRenderSharedSidebarAndServerFilters() throws Exception {
        MockMvc mvc = webAppContextSetup(context).apply(springSecurity()).build();
        members.saveAndFlush(new MemberEntity("rentalpageuser", "hash", "대여회원", "rentalpage@example.com"));
        for (String path : new String[]{"/rental/borrower-list", "/rental/lender-list"}) {
            String html = mvc.perform(get(path).param("status", "승인").with(user("rentalpageuser")))
                    .andExpect(status().isOk())
                    .andExpect(model().attribute("selectedStatus", "승인"))
                    .andReturn().getResponse().getContentAsString();
            assertThat(html).contains("mypage-sidebar", "profile-image-modal", "status=", "filter-tab active");
            assertThat(html).doesNotContain("fetch(", "/js/member/mypage.js", "rental-status-form");
        }
    }
}
