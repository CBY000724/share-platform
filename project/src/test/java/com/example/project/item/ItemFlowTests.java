package com.example.project.item;

import com.example.project.item.entity.CategoryEntity;
import com.example.project.item.entity.ItemEntity;
import com.example.project.item.repository.CategoryRepository;
import com.example.project.item.repository.ItemRepository;
import com.example.project.member.entity.MemberEntity;
import com.example.project.member.repository.MemberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import java.io.ByteArrayOutputStream;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// 요청 바깥에 트랜잭션을 두지 않아 LAZY 연관 데이터의 JSON 변환도 실제 요청처럼 확인합니다.
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:item-flow-test;DB_CLOSE_DELAY=-1")
class ItemFlowTests {
    @Autowired WebApplicationContext context;
    @Autowired ItemRepository items;
    @Autowired CategoryRepository categories;
    @Autowired MemberRepository members;
    MockMvc mvc;
    Long itemId;
    Long categoryId;

    @BeforeEach void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        items.deleteAll();
        categories.deleteAll();
        members.deleteAll();
        MemberEntity owner = members.save(new MemberEntity("itemowner", "unused-hash", "Owner", "owner@example.com"));
        members.save(new MemberEntity("othermember", "unused-hash", "Other", "other@example.com"));
        CategoryEntity category = categories.save(new CategoryEntity("Camping"));
        categoryId = category.getId();
        itemId = items.save(new ItemEntity("Database tent", "Real description", 15000, category, owner)).getId();
    }

    @Test void categoryJsonContainsOnlyViewDataWithoutLazyFailure() throws Exception {
        mvc.perform(get("/categories/" + categoryId + "/items"))
            .andExpect(status().isOk()).andExpect(jsonPath("$[0].title").value("Database tent"))
            .andExpect(jsonPath("$[0].categoryName").value("Camping"))
            .andExpect(jsonPath("$[0].imageUrl").value("/images/item-placeholder.svg"))
            .andExpect(jsonPath("$[0].member").doesNotExist())
            .andExpect(jsonPath("$[0].passwordHash").doesNotExist());
        mvc.perform(get("/categories/" + categoryId + "/items").param("page", "-1"))
            .andExpect(status().isBadRequest());
    }

    @Test void pagesSearchAndStaticFilesWork() throws Exception {
        mvc.perform(get("/categories/category-page")).andExpect(status().isOk());
        mvc.perform(get("/js/Item.js")).andExpect(status().isOk());
        mvc.perform(get("/css/Item.css")).andExpect(status().isOk());
        mvc.perform(get("/images/item-placeholder.svg")).andExpect(status().isOk());
        mvc.perform(get("/items/item/" + itemId)).andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Database tent")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("15000")));
        mvc.perform(get("/items").param("keyword", "tent")).andExpect(status().isOk())
            .andExpect(model().attribute("items", org.hamcrest.Matchers.hasSize(1)));
        mvc.perform(get("/items").param("keyword", "missing")).andExpect(status().isOk())
            .andExpect(model().attribute("items", org.hamcrest.Matchers.hasSize(0)));
        mvc.perform(get("/items/item/999999")).andExpect(status().isNotFound());
    }

    @Test void anonymousAndCsrfLessWritesAreBlocked() throws Exception {
        mvc.perform(delete("/categories/items/" + itemId)).andExpect(status().isForbidden());
        mvc.perform(delete("/categories/items/" + itemId).with(csrf()))
            .andExpect(redirectedUrl("/member/login"));
        assertThat(items.existsById(itemId)).isTrue();
    }

    @Test void otherMemberCannotEditOrDelete() throws Exception {
        mvc.perform(get("/items/item/" + itemId + "/edit").with(user("othermember")))
            .andExpect(status().isForbidden());
        mvc.perform(post("/items/item/" + itemId + "/edit").with(user("othermember")).with(csrf())
            .param("title", "Changed").param("description", "Changed").param("price", "1"))
            .andExpect(status().isForbidden());
        mvc.perform(delete("/categories/items/" + itemId).with(user("othermember")).with(csrf()))
            .andExpect(status().isForbidden());
        assertThat(items.findById(itemId).orElseThrow().getTitle()).isEqualTo("Database tent");
    }

    @Test void ownerCanEditAndDelete() throws Exception {
        mvc.perform(get("/items/item/" + itemId + "/edit").with(user("itemowner")))
            .andExpect(status().isOk());
        mvc.perform(post("/items/item/" + itemId + "/edit").with(user("itemowner")).with(csrf())
            .param("title", "Updated tent").param("description", "Updated").param("price", "20000"))
            .andExpect(status().is3xxRedirection());
        assertThat(items.findById(itemId).orElseThrow().getTitle()).isEqualTo("Updated tent");
        mvc.perform(delete("/categories/items/" + itemId).with(user("itemowner")).with(csrf()))
            .andExpect(status().isNoContent());
        assertThat(items.existsById(itemId)).isFalse();
    }

    @Test void imageUploadStoresRealImageAndUsesLoggedInOwner() throws Exception {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(4, 4, BufferedImage.TYPE_INT_RGB), "png", output);
        mvc.perform(multipart("/categories/items")
            .file(new MockMultipartFile("file", "tent.png", "image/png", output.toByteArray()))
            .param("title", "Uploaded tent").param("price", "5000").param("categoryId", categoryId.toString())
            .param("memberId", "999999").with(user("itemowner")).with(csrf().asHeader()))
            .andExpect(status().isOk());
        ItemEntity saved = items.findByTitleContaining("Uploaded tent").getFirst();
        assertThat(saved.getImageBytes()).isNotEmpty();
        assertThat(saved.getMember().getId()).isEqualTo(members.findByUsername("itemowner").orElseThrow().getId());
        mvc.perform(get("/items/item/" + saved.getId() + "/image"))
            .andExpect(status().isOk()).andExpect(content().contentType("image/png"))
            .andExpect(content().bytes(saved.getImageBytes()));
    }

    @Test void linkedRentalBlocksDeletionAndAdminCanManage() throws Exception {
        var jdbc = new org.springframework.jdbc.core.JdbcTemplate(context.getBean(javax.sql.DataSource.class));
        Long ownerId = members.findByUsername("itemowner").orElseThrow().getId();
        jdbc.update("insert into rental (member_id, item_id, requested_at, rental_start_date, rental_end_date, rental_status) values (?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, ?)",
                ownerId, itemId, "RETURNED");
        try {
            mvc.perform(delete("/categories/items/" + itemId).with(user("itemowner")).with(csrf()))
                .andExpect(status().isConflict());
            assertThat(items.existsById(itemId)).isTrue();
        } finally {
            jdbc.update("delete from rental where item_id = ?", itemId);
        }
        jdbc.update("update member set member_role = 'ADMIN' where username = 'othermember'");
        mvc.perform(get("/items/item/" + itemId + "/edit").with(user("othermember")))
            .andExpect(status().isOk());
    }

    @Test void invalidPriceAndFileDoNotCreateItems() throws Exception {
        mvc.perform(post("/categories/items").param("title", "Invalid").param("price", "-1")
            .param("categoryId", categoryId.toString()).with(user("itemowner")).with(csrf()))
            .andExpect(status().isBadRequest());
        mvc.perform(multipart("/categories/items")
            .file(new MockMultipartFile("file", "fake.png", "image/png", "not an image".getBytes()))
            .param("title", "Invalid").param("price", "1").param("categoryId", categoryId.toString())
            .with(user("itemowner")).with(csrf().asHeader())).andExpect(status().isBadRequest());
        assertThat(items.count()).isEqualTo(1);
    }
}
