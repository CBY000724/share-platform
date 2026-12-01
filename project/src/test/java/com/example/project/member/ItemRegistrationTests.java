package com.example.project.member;

import com.example.project.item.entity.*;
import com.example.project.item.repository.*;
import com.example.project.item.service.ItemService;
import com.example.project.member.entity.MemberEntity;
import com.example.project.member.repository.MemberRepository;
import com.example.project.rental.dto.RentalRequestDto;
import com.example.project.rental.entity.RentalEntity;
import com.example.project.rental.repository.RentalRepository;
import com.example.project.rental.service.RentalValidator;
import com.example.project.rental.service.RentalStatusService;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import static org.assertj.core.api.Assertions.*;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup;

@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:item-registration-tests;DB_CLOSE_DELAY=-1", "spring.sql.init.mode=never"})
@Transactional
class ItemRegistrationTests {
    @Autowired WebApplicationContext context;
    @Autowired MemberRepository members;
    @Autowired CategoryRepository categories;
    @Autowired ItemRepository items;
    @Autowired RentalRepository rentals;
    @Autowired ItemService service;
    @Autowired RentalValidator validator;
    @Autowired RentalStatusService statusService;
    MockMvc mvc;
    MemberEntity owner;
    CategoryEntity category;
    LocalDate from = LocalDate.now().plusDays(5), until = LocalDate.now().plusDays(15);
    @BeforeEach void setup() {
        mvc = webAppContextSetup(context).apply(springSecurity()).build();
        owner = members.saveAndFlush(new MemberEntity("registerowner", "hash", "등록자", "register@example.com"));
        category = categories.saveAndFlush(new CategoryEntity("등록 테스트"));
    }
    @Test void pageRequiresLoginAndUsesCommonHeader() throws Exception {
        mvc.perform(get("/items/new")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/items/new").with(user(owner.getUsername())))
                .andExpect(status().isOk()).andExpect(content().string(containsString("site-header-brand")))
                .andExpect(content().string(containsString("name=\"availableFrom\"")))
                .andExpect(content().string(containsString("multipart/form-data")))
                .andExpect(content().string(containsString("name=\"_csrf\"")));
    }
    @Test void formSavesDatesAndRedirectsToDetail() throws Exception {
        mvc.perform(multipart("/items/add").with(user(owner.getUsername())).with(csrf())
                .param("title", "등록한 물품").param("description", "설명").param("price", "12000")
                .param("categoryId", category.getId().toString())
                .param("availableFrom", from.toString()).param("availableUntil", until.toString()))
                .andExpect(status().is3xxRedirection());
        ItemEntity item = items.findByTitleContaining("등록한 물품").getFirst();
        assertThat(item.getAvailableFrom()).isEqualTo(from);
        assertThat(item.getAvailableUntil()).isEqualTo(until);
        mvc.perform(get("/items/item/" + item.getId())).andExpect(status().isOk())
                .andExpect(content().string(containsString("대여 가능 기간")));
    }
    @Test void invalidDatesKeepInputWithoutSaving() throws Exception {
        long count = items.count();
        mvc.perform(multipart("/items/add").with(user(owner.getUsername())).with(csrf())
                .param("title", "보존할 이름").param("price", "12000").param("categoryId", category.getId().toString())
                .param("availableFrom", until.toString()).param("availableUntil", from.toString()))
                .andExpect(status().isOk()).andExpect(view().name("item/itemRegister"))
                .andExpect(model().attributeExists("error"))
                .andExpect(content().string(containsString("보존할 이름")));
        assertThat(items.count()).isEqualTo(count);
        assertThatThrownBy(() -> service.createItem("물품", "", 1000, category.getId(), owner.getId(),
                LocalDate.now().minusDays(1), until, null)).isInstanceOf(IllegalArgumentException.class);
    }
    @Test void malformedInputIsHandledAndCsrfRequired() throws Exception {
        mvc.perform(multipart("/items/add").with(user(owner.getUsername())).with(csrf())
                .param("price", "bad")).andExpect(status().isOk()).andExpect(model().attributeExists("error"));
        mvc.perform(multipart("/items/add").with(user(owner.getUsername()))).andExpect(status().isForbidden());
    }
    @Test void requestMustFitRangeAndLegacyItemsWork() {
        ItemEntity item = items.saveAndFlush(new ItemEntity("기간 물품", "", 1000, category, owner));
        item.updateAvailability(from, until);
        RentalRequestDto request = new RentalRequestDto();
        request.setRentalStartDate(from.atStartOfDay()); request.setRentalEndDate(until.atTime(23,59));
        assertThatCode(() -> validator.validatorRentalPeriod(item.getId(), request)).doesNotThrowAnyException();
        request.setRentalStartDate(from.minusDays(1).atStartOfDay());
        assertThatThrownBy(() -> validator.validatorRentalPeriod(item.getId(), request))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("대여 가능 기간");
        item.updateAvailability(null, null);
        assertThatCode(() -> validator.validatorRentalPeriod(item.getId(), request)).doesNotThrowAnyException();
    }
    @Test void approvalRechecksRangeAndEditCannotExcludeReservations() {
        ItemEntity item = items.saveAndFlush(new ItemEntity("예약 물품", "", 1000, category, owner));
        item.updateAvailability(from, until);
        MemberEntity borrower = members.saveAndFlush(new MemberEntity("registerborrower", "hash", "신청자", "b@example.com"));
        RentalEntity rental = rentals.saveAndFlush(new RentalEntity(borrower, item, from.atStartOfDay(), until.atTime(23,59), "신청"));
        item.updateAvailability(from.plusDays(1), until);
        assertThatThrownBy(() -> statusService.approveRental(rental.getId(), owner.getUsername()))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("대여 가능 기간");
        item.updateAvailability(from, until); rental.approve();
        assertThatThrownBy(() -> service.updateItem(item.getId(), "예약 물품", "", 1000, from.plusDays(1), until))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("제외할 수 없습니다");
    }
    @Test void editPageShowsAndSavesAvailability() throws Exception {
        ItemEntity item = items.saveAndFlush(new ItemEntity("수정 물품", "", 1000, category, owner));
        item.updateAvailability(from, until);
        mvc.perform(get("/items/item/" + item.getId() + "/edit").with(user(owner.getUsername())))
                .andExpect(status().isOk()).andExpect(content().string(containsString("name=\"availableUntil\"")));
        mvc.perform(post("/items/item/" + item.getId() + "/edit").with(user(owner.getUsername())).with(csrf())
                .param("title", "수정 완료").param("price", "1000")
                .param("availableFrom", from.toString()).param("availableUntil", until.plusDays(1).toString()))
                .andExpect(redirectedUrl("/items/item/" + item.getId()));
        assertThat(item.getAvailableUntil()).isEqualTo(until.plusDays(1));
    }
}
