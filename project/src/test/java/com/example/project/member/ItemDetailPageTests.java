package com.example.project.member;

import com.example.project.item.entity.ItemEntity;
import com.example.project.item.entity.CategoryEntity;
import com.example.project.item.repository.ItemRepository;
import com.example.project.item.repository.CategoryRepository;
import com.example.project.member.entity.MemberEntity;
import com.example.project.member.repository.MemberRepository;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.context.WebApplicationContext;
import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup;

// 테스트 트랜잭션 없이 OSIV가 꺼진 실제 화면과 같은 조건에서 연관 정보도 표시되는지 확인합니다.
@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:item-detail-page-tests;DB_CLOSE_DELAY=-1", "spring.sql.init.mode=never"})
class ItemDetailPageTests {
    @Autowired WebApplicationContext context;
    @Autowired ItemRepository items;
    @Autowired CategoryRepository categories;
    @Autowired MemberRepository members;
    MockMvc mvc;
    MemberEntity owner, borrower;
    ItemEntity item;
    @BeforeEach void setup() {
        mvc = webAppContextSetup(context).apply(springSecurity()).build();
        String suffix = UUID.randomUUID().toString().substring(0,8);
        owner = members.saveAndFlush(new MemberEntity("owner"+suffix,"hash","소유자이름","o"+suffix+"@example.com"));
        borrower = members.saveAndFlush(new MemberEntity("borrow"+suffix,"hash","대여자이름","b"+suffix+"@example.com"));
        CategoryEntity category = categories.saveAndFlush(new CategoryEntity("캠핑카테고리"));
        item = new ItemEntity("좌우형 상세 물품","상세 설명",12000,category,owner);
        item.updateAvailability(LocalDate.now().plusDays(1),LocalDate.now().plusDays(20));
        item = items.saveAndFlush(item);
    }
    @Test void anonymousSeesCommonHeaderOwnerCategoryAndLoginFavorite() throws Exception {
        mvc.perform(get("/items/item/"+item.getId())).andExpect(status().isOk())
                .andExpect(content().string(containsString("site-header-brand")))
                .andExpect(content().string(containsString("소유자이름")))
                .andExpect(content().string(containsString("캠핑카테고리")))
                .andExpect(content().string(containsString("로그인 후 찜하기")))
                .andExpect(content().string(containsString("대여 신청하기")))
                .andExpect(content().string(not(containsString("물품 삭제"))));
    }
    @Test void ownerGetsManagementInsteadOfRentalAction() throws Exception {
        mvc.perform(get("/items/item/"+item.getId()).with(user(owner.getUsername())))
                .andExpect(status().isOk()).andExpect(content().string(containsString("물품 수정")))
                .andExpect(content().string(containsString("물품 삭제")))
                .andExpect(content().string(not(containsString("대여 신청하기"))))
                .andExpect(content().string(containsString("name=\"_csrf\"")));
    }
    @Test void borrowerCanFavoriteAndUnfavoriteFromDetail() throws Exception {
        mvc.perform(get("/items/item/"+item.getId()).with(user(borrower.getUsername())))
                .andExpect(status().isOk()).andExpect(content().string(containsString("♡ 찜하기")));
        mvc.perform(post("/member/me/favorites/"+item.getId()).with(user(borrower.getUsername())).with(csrf()))
                .andExpect(status().is3xxRedirection());
        mvc.perform(get("/items/item/"+item.getId()).with(user(borrower.getUsername())))
                .andExpect(status().isOk()).andExpect(content().string(containsString("♥ 찜 해제")));
        mvc.perform(post("/member/me/favorites/"+item.getId()+"/delete").with(user(borrower.getUsername())).with(csrf()))
                .andExpect(status().is3xxRedirection());
    }
    @Test void legacyMissingImageAndDatesRenderWithoutErrors() throws Exception {
        item.updateAvailability(null,null);items.saveAndFlush(item);
        mvc.perform(get("/items/item/"+item.getId())).andExpect(status().isOk())
                .andExpect(content().string(containsString("별도 기간 제한 없음")))
                .andExpect(content().string(containsString("등록된 사진 없음")))
                .andExpect(content().string(containsString("아직 작성된 후기가 없어요")));
    }
    @Test void photoRendersInSharedHeaderLayout() throws Exception {
        item.updateImageUrl("/images/items/family-tent.png");
        items.saveAndFlush(item);
        mvc.perform(get("/items/item/"+item.getId()).with(user(borrower.getUsername())))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/images/items/family-tent.png")))
                .andDo(result -> java.nio.file.Files.writeString(java.nio.file.Path.of("build/item-detail-preview.html"),
                        result.getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8)));
    }
    @Test void homeUsesSameHeaderForGuestsAndMembers() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/css/common/header.css")))
                .andExpect(content().string(containsString("site-header-brand")))
                .andExpect(content().string(not(containsString("home-header"))))
                .andExpect(content().string(not(containsString("site-header-search"))))
                .andExpect(content().string(containsString("회원가입")));
        mvc.perform(get("/").with(user(owner.getUsername())))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("소유자이름")))
                .andExpect(content().string(containsString("로그아웃")))
                .andExpect(content().string(not(containsString("회원가입"))));
    }
}
