package com.example.project.admin;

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
import java.time.LocalDateTime;
import java.util.regex.Pattern;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import static org.assertj.core.api.Assertions.assertThat;

// 실제 HTTP 서버에서 로그인, CSRF, 정지 필터의 실행 순서까지 확인합니다.
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
    "spring.datasource.url=jdbc:h2:mem:suspension-http-test;DB_CLOSE_DELAY=-1",
    "spring.sql.init.mode=never"
})
class MemberSuspensionHttpTests {
    @Autowired Environment environment;
    @Autowired MemberRepository members;
    @Autowired PasswordEncoder passwords;
    @Autowired JdbcTemplate jdbc;
    static int sequence;
    String base;
    String adminName;
    String memberName;
    Long memberId;
    Long adminId;
    HttpClient admin;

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
    HttpResponse<String> rawPost(HttpClient client, String path, String fields) throws Exception {
        return client.send(HttpRequest.newBuilder(URI.create(base + path))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(fields)).build(), HttpResponse.BodyHandlers.ofString());
    }
    HttpResponse<String> login(HttpClient client, String username, String password) throws Exception {
        String csrf = token(get(client, "/member/login").body());
        return rawPost(client, "/member/login", "_csrf=" + encode(csrf) + "&username=" + encode(username) + "&password=" + encode(password));
    }
    HttpResponse<String> action(String path, String fields) throws Exception {
        String csrf = token(get(admin, "/admin").body());
        return rawPost(admin, path, "_csrf=" + encode(csrf) + "&" + fields);
    }
    String suspendPath() { return "/admin/members/" + memberId + "/suspend"; }
    String releasePath() { return "/admin/members/" + memberId + "/release"; }
    @BeforeEach void setup() throws Exception {
        base = "http://localhost:" + environment.getProperty("local.server.port");
        sequence++;
        adminName = "suspendadmin" + sequence;
        memberName = "suspendmember" + sequence;
        adminId = members.save(new MemberEntity(adminName, passwords.encode("Password123!"), "관리자", "admin@example.com")).getId();
        jdbc.update("update member set member_role = 'ADMIN' where id = ?", adminId);
        memberId = members.save(new MemberEntity(memberName, passwords.encode("Password123!"), "회원", "member@example.com")).getId();
        admin = client();
        assertThat(login(admin, adminName, "Password123!").headers().firstValue("Location").orElseThrow()).endsWith("/member/me");
    }

    @Test void threeDaySuspensionShowsReasonOnlyAfterCorrectPassword() throws Exception {
        assertThat(action(suspendPath(), "days=3&reason=" + encode("미반납 <script>alert(1)</script>")).statusCode()).isEqualTo(302);
        MemberEntity member = members.findById(memberId).orElseThrow();
        assertThat(member.isSuspended()).isTrue();
        assertThat(member.getSuspendedUntil()).isAfter(LocalDateTime.now().plusDays(2));
        assertThat(member.getSuspendedBy()).isEqualTo(adminName);
        HttpClient guest = client();
        assertThat(get(guest, "/member/suspended?memberId=" + memberId).statusCode()).isEqualTo(302);
        assertThat(login(guest, memberName, "wrong").headers().firstValue("Location").orElseThrow()).endsWith("/member/login?error");
        assertThat(get(guest, "/member/suspended").statusCode()).isEqualTo(302);
        assertThat(login(guest, memberName, "Password123!").headers().firstValue("Location").orElseThrow()).endsWith("/member/suspended");
        var notice = get(guest, "/member/suspended");
        assertThat(notice.statusCode()).isEqualTo(200);
        assertThat(notice.body()).contains("미반납", "&lt;script&gt;").doesNotContain("<script>alert(1)</script>");
        assertThat(notice.headers().firstValue("Cache-Control").orElseThrow()).contains("no-store");
        assertThat(get(guest, "/member/me").headers().firstValue("Location").orElseThrow()).endsWith("/member/login");
    }

    @Test void sevenDaysExpireWithoutScheduledJob() throws Exception {
        action(suspendPath(), "days=7&reason=" + encode("약관 위반"));
        assertThat(members.findById(memberId).orElseThrow().getSuspendedUntil()).isAfter(LocalDateTime.now().plusDays(6));
        jdbc.update("update member set suspended_until = ? where id = ?", LocalDateTime.now().minusSeconds(1), memberId);
        HttpClient user = client();
        assertThat(login(user, memberName, "Password123!").headers().firstValue("Location").orElseThrow()).endsWith("/member/me");
        assertThat(get(user, "/member/me").statusCode()).isEqualTo(200);
    }

    @Test void permanentSuspensionAndReleaseRequireNewLogin() throws Exception {
        action(suspendPath(), "days=0&reason=" + encode("반복 위반"));
        assertThat(members.findById(memberId).orElseThrow().isPermanentlySuspended()).isTrue();
        HttpClient user = client();
        login(user, memberName, "Password123!");
        assertThat(get(user, "/member/suspended").body()).contains("영구 정지");
        assertThat(action(releasePath(), "").statusCode()).isEqualTo(302);
        assertThat(members.findById(memberId).orElseThrow().isSuspended()).isFalse();
        assertThat(get(user, "/member/suspended").body()).contains("다시 로그인");
        assertThat(get(user, "/member/me").statusCode()).isEqualTo(302);
        assertThat(login(user, memberName, "Password123!").headers().firstValue("Location").orElseThrow()).endsWith("/member/me");
    }

    @Test void alreadyLoggedInSessionsAreBlockedIncludingOutsideSecurityMatcher() throws Exception {
        HttpClient first = client();
        HttpClient second = client();
        login(first, memberName, "Password123!");
        login(second, memberName, "Password123!");
        action(suspendPath(), "days=3&reason=" + encode("이용 제한"));
        assertThat(get(first, "/member/me").headers().firstValue("Location").orElseThrow()).endsWith("/member/suspended");
        assertThat(get(second, "/categories/category-page").headers().firstValue("Location").orElseThrow()).endsWith("/member/suspended");
        assertThat(get(first, "/member/suspended").statusCode()).isEqualTo(200);
        assertThat(get(first, "/member/me").headers().firstValue("Location").orElseThrow()).endsWith("/member/login");
    }

    @Test void rejectsNonAdminCsrfMissingInvalidInputsAndAdminTargets() throws Exception {
        assertThat(rawPost(admin, suspendPath(), "days=3&reason=test").statusCode()).isEqualTo(403);
        HttpClient normal = client();
        login(normal, memberName, "Password123!");
        String csrf = token(get(normal, "/member/me").body());
        assertThat(rawPost(normal, suspendPath(), "_csrf=" + encode(csrf) + "&days=3&reason=test").statusCode()).isEqualTo(403);
        assertThat(rawPost(normal, releasePath(), "_csrf=" + encode(csrf)).statusCode()).isEqualTo(403);
        action(suspendPath(), "days=99&reason=test");
        assertThat(members.findById(memberId).orElseThrow().isSuspended()).isFalse();
        action(suspendPath(), "days=3&reason=%20");
        assertThat(members.findById(memberId).orElseThrow().isSuspended()).isFalse();
        action("/admin/members/" + adminId + "/suspend", "days=0&reason=test");
        assertThat(members.findById(adminId).orElseThrow().isSuspended()).isFalse();
        assertThat(get(admin, "/admin").statusCode()).isEqualTo(200);
    }
}
