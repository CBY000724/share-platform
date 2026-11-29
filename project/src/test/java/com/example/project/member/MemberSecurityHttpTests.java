package com.example.project.member;

import com.example.project.member.repository.MemberRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import static org.assertj.core.api.Assertions.assertThat;

// 실제 HTTP 서버로 업로드 필터 순서와 브라우저의 세션 쿠키 변경을 확인합니다.
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.datasource.url=jdbc:h2:mem:security-http-test;DB_CLOSE_DELAY=-1")
class MemberSecurityHttpTests {
    @Autowired Environment environment;
    @Autowired MemberRepository repository;

    String csrfToken(String html) {
        Matcher matcher = Pattern.compile("name=\"_csrf\"[^>]*value=\"([^\"]+)\"").matcher(html);
        assertThat(matcher.find()).isTrue();
        return matcher.group(1);
    }

    String form(String token, String fields) {
        return "_csrf=" + URLEncoder.encode(token, StandardCharsets.UTF_8) + "&" + fields;
    }

    HttpResponse<String> post(HttpClient client, String url, String data) throws Exception {
        return client.send(HttpRequest.newBuilder(URI.create(url))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(data)).build(), HttpResponse.BodyHandlers.ofString());
    }

    @Test void realFormLoginRotatesSessionAndMultipartCsrfWorks() throws Exception {
        CookieManager cookies = new CookieManager(null, CookiePolicy.ACCEPT_ALL);
        HttpClient client = HttpClient.newBuilder().cookieHandler(cookies).followRedirects(HttpClient.Redirect.NEVER).build();
        String base = "http://localhost:" + environment.getProperty("local.server.port");
        var signupPage = client.send(HttpRequest.newBuilder(URI.create(base + "/member/signup")).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertThat(signupPage.statusCode()).isEqualTo(200);
        var signup = post(client, base + "/member/signup", form(csrfToken(signupPage.body()),
                "username=httpuser&password=password123&passwordConfirm=password123&name=HttpUser&email=http%40example.com&postcode=12345&roadAddress=TestRoad"));
        assertThat(signup.statusCode()).isEqualTo(302);
        var loginPage = client.send(HttpRequest.newBuilder(URI.create(base + "/member/login")).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        String oldId = cookies.getCookieStore().getCookies().getFirst().getValue();
        var login = post(client, base + "/member/login", form(csrfToken(loginPage.body()),
                "username=httpuser&password=password123"));
        assertThat(login.statusCode()).isEqualTo(302);
        assertThat(cookies.getCookieStore().getCookies().getFirst().getValue()).isNotEqualTo(oldId);
        var me = client.send(HttpRequest.newBuilder(URI.create(base + "/member/me")).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertThat(me.statusCode()).isEqualTo(200);
        String token = csrfToken(me.body());
        var output = new java.io.ByteArrayOutputStream();
        javax.imageio.ImageIO.write(new java.awt.image.BufferedImage(4, 4, java.awt.image.BufferedImage.TYPE_INT_RGB), "png", output);
        byte[] png = output.toByteArray();
        String boundary = "MemberImageTestBoundary";
        // 토큰을 파일 뒤에 배치하여 실제 브라우저의 multipart 폼과 같은 흐름을 확인합니다.
        var body = new java.io.ByteArrayOutputStream();
        body.write(("--" + boundary + "\r\nContent-Disposition: form-data; name=\"image\"; filename=\"test.png\"\r\n"
                + "Content-Type: image/png\r\n\r\n").getBytes(StandardCharsets.UTF_8));
        body.write(png);
        body.write(("\r\n--" + boundary + "\r\nContent-Disposition: form-data; name=\"_csrf\"\r\n\r\n"
                + token + "\r\n--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));
        var upload = client.send(HttpRequest.newBuilder(URI.create(base + "/member/me/profile-image"))
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .POST(HttpRequest.BodyPublishers.ofByteArray(body.toByteArray())).build(), HttpResponse.BodyHandlers.ofString());
        assertThat(upload.statusCode()).isEqualTo(302);
        assertThat(repository.findByUsername("httpuser").orElseThrow().getProfileImage()).isNotEmpty();
    }
}
