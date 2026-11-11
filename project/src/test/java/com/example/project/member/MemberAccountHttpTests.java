package com.example.project.member;

import com.example.project.member.entity.MemberEntity;
import com.example.project.member.repository.MemberRepository;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
    "spring.datasource.url=jdbc:h2:mem:member-account-test;DB_CLOSE_DELAY=-1",
    "spring.sql.init.mode=never"
})
class MemberAccountHttpTests {
    @Autowired Environment environment;
    @Autowired MemberRepository repository;
    @Autowired PasswordEncoder passwords;
    static int sequence;
    String base;
    String username;
    Long memberId;
    HttpClient user;

    HttpClient client() {
        return HttpClient.newBuilder().cookieHandler(new CookieManager(null, CookiePolicy.ACCEPT_ALL))
                .followRedirects(HttpClient.Redirect.NEVER).build();
    }
    HttpResponse<String> get(HttpClient client, String path) throws Exception {
        return client.send(HttpRequest.newBuilder(URI.create(base + path)).GET().build(), HttpResponse.BodyHandlers.ofString());
    }
    String token(String html) {
        var match = Pattern.compile("name=\"_csrf\"[^>]*value=\"([^\"]+)\"").matcher(html);
        assertThat(match.find()).isTrue();
        return match.group(1);
    }
    String encode(String text) { return URLEncoder.encode(text, StandardCharsets.UTF_8); }
    HttpResponse<String> post(HttpClient client, String path, String csrf, String fields) throws Exception {
        return client.send(HttpRequest.newBuilder(URI.create(base + path))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString("_csrf=" + encode(csrf) + "&" + fields)).build(), HttpResponse.BodyHandlers.ofString());
    }
    HttpResponse<String> login(HttpClient client, String password) throws Exception {
        return post(client, "/member/login", token(get(client, "/member/login").body()),
                "username=" + username + "&password=" + encode(password));
    }
    @BeforeEach void setup() throws Exception {
        base = "http://localhost:" + environment.getProperty("local.server.port");
        username = "accountuser" + (++sequence);
        memberId = repository.save(new MemberEntity(username, passwords.encode("Password123!"), "Original", "original@example.com")).getId();
        user = client();
        assertThat(login(user, "Password123!").headers().firstValue("Location").orElseThrow()).endsWith("/member/me");
    }

    @Test void onlyNicknameChangesEvenIfClientSubmitsEmailOrUsername() throws Exception {
        var edit = get(user, "/member/me/edit");
        assertThat(edit.statusCode()).isEqualTo(200);
        assertThat(edit.body()).contains("original@example.com", "비밀번호 변경").doesNotContain("name=\"email\"");
        assertThat(post(user, "/member/me/edit", token(edit.body()),
                "name=Updated&email=attacker%40example.com&username=hacked").statusCode()).isEqualTo(302);
        MemberEntity member = repository.findById(memberId).orElseThrow();
        assertThat(member.getName()).isEqualTo("Updated");
        assertThat(member.getEmail()).isEqualTo("original@example.com");
        assertThat(member.getUsername()).isEqualTo(username);
    }

    @Test void twoStepPasswordChangeRejectsBypassAndInvalidInputsAndLogsOutAllSessions() throws Exception {
        String originalHash = repository.findById(memberId).orElseThrow().getPasswordHash();
        HttpClient otherDevice = client();
        login(otherDevice, "Password123!");
        assertThat(get(user, "/member/me/password").headers().firstValue("Location").orElseThrow())
                .endsWith("/member/me/password/verify");
        String csrf = token(get(user, "/member/me/edit").body());
        assertThat(post(user, "/member/me/password", csrf, "newPassword=NewPassword123!&passwordConfirm=NewPassword123!")
                .headers().firstValue("Location").orElseThrow()).endsWith("/member/me/password/verify");
        assertThat(repository.findById(memberId).orElseThrow().getPasswordHash()).isEqualTo(originalHash);
        csrf = token(get(user, "/member/me/password/verify").body());
        assertThat(post(user, "/member/me/password/verify", csrf, "currentPassword=wrong")
                .headers().firstValue("Location").orElseThrow()).endsWith("/member/me/password/verify");
        assertThat(get(user, "/member/me/password").headers().firstValue("Location").orElseThrow()).endsWith("/member/me/password/verify");
        csrf = token(get(user, "/member/me/password/verify").body());
        assertThat(post(user, "/member/me/password/verify", csrf, "currentPassword=Password123!")
                .headers().firstValue("Location").orElseThrow()).endsWith("/member/me/password");
        var form = get(user, "/member/me/password");
        assertThat(form.statusCode()).isEqualTo(200);
        assertThat(form.body()).doesNotContain(originalHash, "Password123!");
        csrf = token(form.body());
        post(user, "/member/me/password", csrf, "newPassword=NewPassword123!&passwordConfirm=WrongPassword123!");
        assertThat(get(user, "/member/me/password").body()).contains("새 비밀번호가 일치하지 않습니다.");
        post(user, "/member/me/password", csrf, "newPassword=short&passwordConfirm=short");
        assertThat(repository.findById(memberId).orElseThrow().getPasswordHash()).isEqualTo(originalHash);
        String longPassword = encode("가".repeat(25));
        post(user, "/member/me/password", csrf, "newPassword=" + longPassword + "&passwordConfirm=" + longPassword);
        assertThat(repository.findById(memberId).orElseThrow().getPasswordHash()).isEqualTo(originalHash);
        assertThat(post(user, "/member/me/password", csrf, "newPassword=NewPassword123!&passwordConfirm=NewPassword123!")
                .headers().firstValue("Location").orElseThrow()).endsWith("/member/login");
        String newHash = repository.findById(memberId).orElseThrow().getPasswordHash();
        assertThat(newHash).isNotEqualTo(originalHash).isNotEqualTo("NewPassword123!");
        assertThat(passwords.matches("NewPassword123!", newHash)).isTrue();
        assertThat(get(user, "/member/me").headers().firstValue("Location").orElseThrow()).endsWith("/member/login");
        assertThat(get(otherDevice, "/member/me").headers().firstValue("Location").orElseThrow()).endsWith("/member/login");
        assertThat(login(user, "Password123!").headers().firstValue("Location").orElseThrow()).endsWith("/member/login?error");
        assertThat(login(user, "NewPassword123!").headers().firstValue("Location").orElseThrow()).endsWith("/member/me");
        assertThat(get(user, "/member/me").statusCode()).isEqualTo(200);
    }

    @Test void csrfAndAnonymousRequestsCannotChangePassword() throws Exception {
        String originalHash = repository.findById(memberId).orElseThrow().getPasswordHash();
        assertThat(post(user, "/member/me/password/verify", "invalid", "currentPassword=Password123!").statusCode()).isEqualTo(403);
        assertThat(post(user, "/member/me/password", "invalid", "newPassword=Password456!&passwordConfirm=Password456!").statusCode()).isEqualTo(403);
        assertThat(get(client(), "/member/me/password").headers().firstValue("Location").orElseThrow()).endsWith("/member/login");
        assertThat(repository.findById(memberId).orElseThrow().getPasswordHash()).isEqualTo(originalHash);
    }
}
