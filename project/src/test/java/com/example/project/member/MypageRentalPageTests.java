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
