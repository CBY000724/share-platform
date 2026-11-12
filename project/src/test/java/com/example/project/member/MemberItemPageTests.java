package com.example.project.member;

import com.example.project.item.entity.ItemEntity;
import com.example.project.item.repository.ItemRepository;
import com.example.project.member.entity.MemberEntity;
import com.example.project.member.repository.MemberRepository;
import com.example.project.review.favorite.entity.FavoriteEntity;
import com.example.project.review.favorite.repository.FavoriteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:member-items-test;DB_CLOSE_DELAY=-1",
    "spring.sql.init.mode=never"
})
@Transactional
class MemberItemPageTests {
    @Autowired WebApplicationContext context;
    @Autowired MemberRepository members;
    @Autowired ItemRepository items;
    @Autowired FavoriteRepository favorites;
    MockMvc mvc;
    MemberEntity owner;

    @BeforeEach void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        owner = members.saveAndFlush(new MemberEntity("pageowner", "unused-hash", "Owner", "owner@example.com"));
    }

    @Test void anonymousCannotOpenMyItems() throws Exception {
        mvc.perform(get("/member/me/items"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/member/login"));
    }

    @Test void onlyOwnItemsAreShownEvenIfAnotherMemberIdIsSubmitted() throws Exception {
        MemberEntity other = members.saveAndFlush(new MemberEntity("otheruser", "unused-hash", "Other", "other@example.com"));
        items.saveAndFlush(new ItemEntity("OwnerOnlyItem", "description", 1500, null, owner));
        items.saveAndFlush(new ItemEntity("OtherPrivateItem", "description", 2500, null, other));
        mvc.perform(get("/member/me/items").with(user(owner.getUsername()))
                        .param("memberId", other.getId().toString()))
                .andExpect(status().isOk()).andExpect(view().name("item/myItem"))
                .andExpect(content().string(containsString("OwnerOnlyItem")))
                .andExpect(content().string(not(containsString("OtherPrivateItem"))));
    }

    @Test void emptyListAndMypageLinksRender() throws Exception {
        mvc.perform(get("/member/me/items").with(user(owner.getUsername())))
                .andExpect(status().isOk()).andExpect(model().attributeExists("items", "headerMember"));
        mvc.perform(get("/member/me").with(user(owner.getUsername())))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/member/me/items\"")))
                .andExpect(content().string(containsString("href=\"/member/me/favorites\"")));
    }

    @Test void linkedFavoritePageShowsSavedFavorite() throws Exception {
        ItemEntity item = items.saveAndFlush(new ItemEntity("FavoriteItem", "description", 3000, null, owner));
        favorites.saveAndFlush(new FavoriteEntity(owner, item));
        mvc.perform(get("/member/me/favorites").with(user(owner.getUsername())))
                .andExpect(status().isOk()).andExpect(view().name("review/favorite/list"))
                .andExpect(content().string(containsString("FavoriteItem")));
    }
}
