package com.example.project.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.multipart.support.MultipartFilter;
import com.example.project.member.security.MemberLoginSuccessHandler;
import com.example.project.member.security.MemberSuspensionFilter;
import com.example.project.member.repository.MemberRepository;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public BCryptPasswordEncoder bCryptPasswordEncoder() {
        // 회원가입과 비밀번호 검증에 같은 BCrypt 인코더를 사용합니다.
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http,
            MemberLoginSuccessHandler loginHandler) throws Exception {

        // 공개 물품 상세에서도 로그인 정보와 찜 폼의 CSRF 토큰을 사용합니다.
        http.securityMatcher("/", "/admin", "/admin/**", "/member/**", "/rental/**", "/api/rental/**", "/h2-console/**", "/css/**",

                "/reviews", "/reviews/**", "/items/item/{id}",
                "/items/**", "/api/items/*/review-summary", "/api/items/*/reviews", "/categories/category-page");


        http.authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.GET, "/api/members/username-availability").permitAll()
                .requestMatchers("/admin", "/admin/**").hasRole("ADMIN")
                .requestMatchers("/member/signup", "/member/login", "/member/suspended", "/css/**", "/h2-console/**").permitAll()
                .requestMatchers("/member/me/**", "/rental/**", "/api/rental/**").authenticated()
                // 작성 화면도 GET이므로 공개 조회 규칙보다 먼저 검사합니다.
                .requestMatchers("/reviews/page", "/reviews/*/edit", "/reviews/my", "/reviews/my/**").authenticated()
                .requestMatchers(HttpMethod.GET, "/reviews", "/reviews/**").permitAll()
                // 등록, 수정, 삭제 등 앞의 공개 조회 규칙에 해당하지 않는 요청은 로그인이 필요합니다.
                .requestMatchers("/reviews", "/reviews/**").authenticated()
                .requestMatchers(HttpMethod.POST, "/items/add").authenticated()
                .requestMatchers(HttpMethod.GET, "/items/new").authenticated()
                .anyRequest().permitAll());

        // 일반 회원 요청은 CSRF 보호를 유지합니다. 개발용 H2 콘솔만 제외합니다.
        http.csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"));
        http.headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));

        http.formLogin(auth -> auth
                .loginPage("/member/login")
                .loginProcessingUrl("/member/login")
                .successHandler(loginHandler)
                .failureUrl("/member/login?error")
                .permitAll());

        http.sessionManagement(auth -> auth.sessionFixation(session -> session.changeSessionId()));

        http.logout(auth -> auth
                .logoutUrl("/member/logout")
                .logoutSuccessUrl("/member/login?logout")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID"));

        return http.build();
    }

    @Bean
    public FilterRegistrationBean<MemberSuspensionFilter> memberSuspensionFilter(
            MemberRepository repository,
            MemberLoginSuccessHandler loginHandler) {
        MemberSuspensionFilter filter = new MemberSuspensionFilter(repository, loginHandler);
        FilterRegistrationBean<MemberSuspensionFilter> registration = new FilterRegistrationBean<>(filter);
        // Security가 로그인 정보를 읽은 다음, Controller가 실행되기 전에 검사합니다.
        registration.setOrder(-90);
        registration.addUrlPatterns("/*");
        return registration;
    }

    @Bean
    public FilterRegistrationBean<MultipartFilter> profileImageMultipartFilter() {
        // 업로드 폼의 CSRF 토큰을 Security가 읽을 수 있도록 파일 폼을 먼저 해석합니다.
        // 이 설정은 프로필 이미지 업로드 주소에만 적용합니다.
        MultipartFilter multipartFilter = new MultipartFilter();
        FilterRegistrationBean<MultipartFilter> registration = new FilterRegistrationBean<>(multipartFilter);
        registration.addUrlPatterns("/member/me/profile-image");
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return registration;
    }
}
