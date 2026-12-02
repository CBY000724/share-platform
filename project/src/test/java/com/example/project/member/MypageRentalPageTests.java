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

    @Test void statusFiltersKeepTotalCountAndOnlyFilterTheList() throws Exception {
        MockMvc mvc = webAppContextSetup(context).apply(springSecurity()).build();
        var lender = members.saveAndFlush(new MemberEntity("countlender", "hash", "소유자", "lender@count.test"));
        var borrower = members.saveAndFlush(new MemberEntity("countborrower", "hash", "대여자", "borrower@count.test"));
        var other = members.saveAndFlush(new MemberEntity("countother", "hash", "다른회원", "other@count.test"));
        var items = context.getBean(com.example.project.item.repository.ItemRepository.class);
        var rentals = context.getBean(com.example.project.rental.repository.RentalRepository.class);
        var item = items.saveAndFlush(new com.example.project.item.entity.ItemEntity("건수 확인 물품", "설명", 1000, null, lender));
        var otherItem = items.saveAndFlush(new com.example.project.item.entity.ItemEntity("다른 물품", "설명", 1000, null, other));
        var start = java.time.LocalDateTime.now().plusDays(2);
        rentals.saveAndFlush(new com.example.project.rental.entity.RentalEntity(borrower, item, start, start.plusDays(1), "대기 신청"));
        var approved = new com.example.project.rental.entity.RentalEntity(borrower, item, start.plusDays(3), start.plusDays(4), "승인 신청");
        approved.approve();
        rentals.saveAndFlush(approved);
        rentals.saveAndFlush(new com.example.project.rental.entity.RentalEntity(other, otherItem, start, start.plusDays(1), "다른 신청"));
        for (String role : new String[]{"borrower", "lender"}) {
            String username = role.equals("borrower") ? borrower.getUsername() : lender.getUsername();
            String listName = role.equals("borrower") ? "rentalList" : "lenderRentalList";
            for (String selected : new String[]{"", "대기", "승인", "반납"}) {
                int expected = selected.isEmpty() ? 2 : selected.equals("반납") ? 0 : 1;
                mvc.perform(get("/rental/" + role + "-list").param("status", selected).with(user(username)))
                        .andExpect(status().isOk())
                        .andExpect(model().attribute("totalRentalCount", 2L))
                        .andExpect(model().attribute(listName, org.hamcrest.Matchers.hasSize(expected)));
            }
        }
    }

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
