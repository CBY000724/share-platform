package com.example.project.member;

import com.example.project.item.entity.*;
import com.example.project.item.repository.*;
import com.example.project.member.entity.MemberEntity;
import com.example.project.member.repository.MemberRepository;
import com.example.project.favorite.repository.FavoriteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup;

@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:favorite-api-test;DB_CLOSE_DELAY=-1", "spring.sql.init.mode=never"})
@Transactional
class FavoriteApiTests {
    @Autowired WebApplicationContext context;
    @Autowired MemberRepository members;
    @Autowired ItemRepository items;
    @Autowired CategoryRepository categories;
    @Autowired FavoriteRepository favorites;
    MockMvc mvc;
    MemberEntity owner, viewer;
    ItemEntity item;
    @BeforeEach void setup() {
        mvc=webAppContextSetup(context).apply(springSecurity()).build();
        owner=members.saveAndFlush(new MemberEntity("heartowner","hash","소유자","owner@heart.test"));
        viewer=members.saveAndFlush(new MemberEntity("heartviewer","hash","찜회원","viewer@heart.test"));
        CategoryEntity category=categories.saveAndFlush(new CategoryEntity("하트 카테고리"));
        item=new ItemEntity("찜 카드 테스트 물품","설명",3500,category,owner);
        item.updateImageUrl("/images/items/family-tent.png");item=items.saveAndFlush(item);
    }
    @Test void addReturnsJsonAndMypageShowsSameItemWithoutSeparateListLink() throws Exception {
        mvc.perform(post("/member/me/favorites/api/"+item.getId()).with(user(viewer.getUsername())).with(csrf()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.favorite").value(true))
                .andExpect(header().doesNotExist("Location"));
        mvc.perform(get("/member/me/favorites").with(user(viewer.getUsername())))
                .andExpect(status().isOk()).andExpect(content().string(containsString("찜 카드 테스트 물품")))
                .andExpect(content().string(containsString("mypage-favorite-grid")))
                .andExpect(content().string(containsString("/images/items/family-tent.png")))
                .andExpect(content().string(not(containsString("내 찜 목록 보기"))))
                .andDo(result -> java.nio.file.Files.writeString(java.nio.file.Path.of("build/favorites-mypage-preview.html"),
                        result.getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8)));
    }

    @Test void favoriteListUsesServerFormsAndReturnsToSameCategory() throws Exception {
        mvc.perform(post("/member/me/favorites/api/" + item.getId()).with(user(viewer.getUsername())).with(csrf()))
                .andExpect(status().isOk());
        mvc.perform(get("/member/me/favorites").with(user(viewer.getUsername())))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("mypage-sidebar")))
                .andExpect(content().string(containsString("name=\"fromList\"")))
                .andExpect(content().string(not(containsString("/js/favorite/favorites.js"))));
        mvc.perform(post("/member/me/favorites/" + item.getId() + "/delete")
                        .param("fromList", "true").param("categoryId", item.getCategory().getId().toString())
                        .with(user(viewer.getUsername())).with(csrf()))
                .andExpect(redirectedUrl("/member/me/favorites?categoryId=" + item.getCategory().getId()));
        mvc.perform(get("/member/me/favorites").with(user(viewer.getUsername())))
                .andExpect(content().string(not(containsString(item.getTitle()))));
        mvc.perform(get("/member/me").param("tab", "favorites").with(user(viewer.getUsername())))
                .andExpect(redirectedUrl("/member/me/favorites"));
    }
    @Test void repeatedAddIsOneRecordAndIdsBelongOnlyToLoggedInMember() throws Exception {
        for(int i=0;i<2;i++) mvc.perform(post("/member/me/favorites/api/"+item.getId())
                .with(user(viewer.getUsername())).with(csrf())).andExpect(status().isOk());
        assertThat(favorites.count()).isEqualTo(1);
        mvc.perform(get("/member/me/favorites/api").with(user(viewer.getUsername())))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0]").value(item.getId().intValue()))
                .andExpect(header().string("Cache-Control",containsString("no-store")));
        mvc.perform(get("/member/me/favorites/api").with(user(owner.getUsername())))
                .andExpect(status().isOk()).andExpect(jsonPath("$",hasSize(0)));
    }
    @Test void removeOnlyChangesOwnFavorites() throws Exception {
        mvc.perform(post("/member/me/favorites/api/"+item.getId()).with(user(viewer.getUsername())).with(csrf())).andExpect(status().isOk());
        mvc.perform(post("/member/me/favorites/api/"+item.getId()+"/delete").with(user(owner.getUsername())).with(csrf())).andExpect(status().isOk());
        assertThat(favorites.existsByMemberIdAndItemId(viewer.getId(),item.getId())).isTrue();
        mvc.perform(post("/member/me/favorites/api/"+item.getId()+"/delete").with(user(viewer.getUsername())).with(csrf()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.favorite").value(false));
        assertThat(favorites.existsByMemberIdAndItemId(viewer.getId(),item.getId())).isFalse();
    }
    @Test void authCsrfOwnershipAndMissingItemAreChecked() throws Exception {
        mvc.perform(post("/member/me/favorites/api/"+item.getId()).with(user(viewer.getUsername()))).andExpect(status().isForbidden());
        mvc.perform(get("/member/me/favorites/api")).andExpect(status().is3xxRedirection());
        mvc.perform(post("/member/me/favorites/api/"+item.getId()).with(user(owner.getUsername())).with(csrf())).andExpect(status().isForbidden());
        mvc.perform(post("/member/me/favorites/api/999999").with(user(viewer.getUsername())).with(csrf())).andExpect(status().isNotFound());
    }
    @Test void heartControlsRenderOnHomeSearchCategoryAndDetail() throws Exception {
        mvc.perform(get("/").with(user(viewer.getUsername()))).andExpect(status().isOk())
                .andExpect(content().string(containsString("favorite-heart")));
        mvc.perform(get("/items").with(user(viewer.getUsername()))).andExpect(status().isOk())
                .andExpect(content().string(containsString("favorite-heart")));
        mvc.perform(get("/categories/category-page").with(user(viewer.getUsername()))).andExpect(status().isOk())
                .andExpect(content().string(containsString("/js/favorite/favorites.js")));
        mvc.perform(get("/items/item/"+item.getId()).with(user(viewer.getUsername()))).andExpect(status().isOk())
                .andExpect(content().string(containsString("data-favorite-id=\""+item.getId()+"\"")));
    }
}
