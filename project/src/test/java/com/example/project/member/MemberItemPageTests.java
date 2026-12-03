package com.example.project.member;

import com.example.project.item.entity.ItemEntity;
import com.example.project.item.entity.CategoryEntity;
import com.example.project.item.repository.CategoryRepository;
import com.example.project.member.service.MemberService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceUnitUtil;
import com.example.project.item.repository.ItemRepository;
import com.example.project.member.entity.MemberEntity;
import com.example.project.member.repository.MemberRepository;
import com.example.project.favorite.entity.FavoriteEntity;
import com.example.project.favorite.repository.FavoriteRepository;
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
    @Autowired CategoryRepository categories;
    @Autowired MemberService memberService;
    @Autowired EntityManager entityManager;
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
                .andExpect(status().isOk()).andExpect(model().attributeExists("items", "headerMember"))
                .andExpect(content().string(containsString("mypage-sidebar-nav")))
                .andExpect(content().string(containsString("/js/member/profile-image-modal.js")))
                .andExpect(content().string(not(containsString("/js/member/mypage.js"))));
        mvc.perform(get("/member/me").with(user(owner.getUsername())))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/member/me/items\"")))
                .andExpect(content().string(not(containsString("내 등록 물품 보기"))))
                .andExpect(content().string(containsString("href=\"/member/me/favorites\"")));
    }

    @Test void linkedFavoritePageShowsSavedFavorite() throws Exception {
        ItemEntity item = items.saveAndFlush(new ItemEntity("FavoriteItem", "description", 3000, null, owner));
        favorites.saveAndFlush(new FavoriteEntity(owner, item));
        mvc.perform(get("/member/me/favorites").with(user(owner.getUsername())))
                .andExpect(status().isOk()).andExpect(view().name("favorite/myFavorites"))
                .andExpect(content().string(containsString("FavoriteItem")));
    }
    @Test void categoryFilterKeepsOnlyOwnItemsInSelectedCategory() throws Exception {
        CategoryEntity camping = categories.saveAndFlush(new CategoryEntity("CampingFilter"));
        CategoryEntity camera = categories.saveAndFlush(new CategoryEntity("CameraFilter"));
        MemberEntity other = members.saveAndFlush(new MemberEntity("anotherowner", "unused-hash", "Other", "another@example.com"));
        items.saveAndFlush(new ItemEntity("OwnCampingItem", "description", 1500, camping, owner));
        items.saveAndFlush(new ItemEntity("OwnCameraItem", "description", 2500, camera, owner));
        items.saveAndFlush(new ItemEntity("OtherCampingItem", "description", 3500, camping, other));
        mvc.perform(get("/member/me/items").param("categoryId", camping.getId().toString())
                        .with(user(owner.getUsername())))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("categories", "selectedCategoryId"))
                .andExpect(content().string(containsString("OwnCampingItem")))
                .andExpect(content().string(not(containsString("OwnCameraItem"))))
                .andExpect(content().string(not(containsString("OtherCampingItem"))))
                .andExpect(content().string(containsString("my-items-categories")))
                .andExpect(content().string(containsString("my-item-photo")))
                .andExpect(content().string(containsString("my-items-grid")))
                .andExpect(content().string(containsString("/items/item/")))
                .andExpect(content().string(containsString("/edit")))
                .andExpect(content().string(containsString("별도 기간 제한 없음")))
                .andDo(result -> java.nio.file.Files.writeString(java.nio.file.Path.of("build/my-items-preview.html"),
                        result.getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8)));
    }

    @Test void categoriesAreLoadedAndUncategorizedItemsRemainInAllList() {
        CategoryEntity category = categories.saveAndFlush(new CategoryEntity("LoadedCategory"));
        items.saveAndFlush(new ItemEntity("CategorizedItem", "description", 1000, category, owner));
        items.saveAndFlush(new ItemEntity("UncategorizedItem", "description", null, null, owner));
        Long memberId = owner.getId();
        entityManager.clear();
        java.util.List<ItemEntity> result = memberService.findMyItems(memberId, null);
        assertThat(result).hasSize(2);
        PersistenceUnitUtil util = entityManager.getEntityManagerFactory().getPersistenceUnitUtil();
        for (ItemEntity item : result) {
            assertThat(util.isLoaded(item, "category")).isTrue();
        }
        assertThat(result.get(0).getTitle()).isEqualTo("UncategorizedItem");
    }

}
