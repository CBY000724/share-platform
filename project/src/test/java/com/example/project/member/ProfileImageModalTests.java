package com.example.project.member;

import com.example.project.member.entity.MemberEntity;
import com.example.project.member.repository.MemberRepository;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup;

@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:profile-modal-test;DB_CLOSE_DELAY=-1", "spring.sql.init.mode=never"})
@Transactional
class ProfileImageModalTests {
    @Autowired WebApplicationContext context;
    @Autowired MemberRepository members;
    @Test void modalKeepsExistingUploadAndResetFormsWorking() throws Exception {
        MockMvc mvc=webAppContextSetup(context).apply(springSecurity()).build();
        MemberEntity member=members.saveAndFlush(new MemberEntity("modaluser","hash","모달회원","modal@example.com"));
        mvc.perform(get("/member/me").with(user(member.getUsername())))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<dialog")))
                .andExpect(content().string(containsString("id=\"profile-image-modal\"")))
                .andExpect(content().string(containsString("name=\"_csrf\"")));
        ByteArrayOutputStream bytes=new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(2,2,BufferedImage.TYPE_INT_RGB),"png",bytes);
        mvc.perform(multipart("/member/me/profile-image")
                .file(new MockMultipartFile("image","profile.png","image/png",bytes.toByteArray()))
                .with(user(member.getUsername())).with(csrf()))
                .andExpect(redirectedUrl("/member/me"));
        assertThat(members.findById(member.getId()).orElseThrow().hasProfileImage()).isTrue();
        mvc.perform(post("/member/me/profile-image/delete").with(user(member.getUsername())).with(csrf()))
                .andExpect(redirectedUrl("/member/me"));
        assertThat(members.findById(member.getId()).orElseThrow().hasProfileImage()).isFalse();
    }
}
