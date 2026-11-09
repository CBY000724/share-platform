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

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public BCryptPasswordEncoder bCryptPasswordEncoder() {
        // 회원가입과 비밀번호 검증에 같은 BCrypt 인코더를 사용합니다.
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http.securityMatcher("/admin", "/admin/**", "/member/**", "/rental/**", "/h2-console/**", "/css/**",
                "/reviews", "/reviews/**", "/api/reviews", "/api/reviews/**");

        http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/admin", "/admin/**").hasRole("ADMIN")
                .requestMatchers("/member/signup", "/member/login", "/css/**", "/h2-console/**").permitAll()
                .requestMatchers("/member/me/**", "/rental/**").authenticated()
                // 리뷰 목록과 상세 조회는 공개하고 작성 화면과 변경 요청에는 로그인을 요구합니다.
                .requestMatchers("/reviews/page").authenticated()
                .requestMatchers(HttpMethod.GET, "/reviews", "/reviews/**", "/api/reviews", "/api/reviews/**").permitAll()
                .requestMatchers("/reviews", "/reviews/**", "/api/reviews", "/api/reviews/**").authenticated()
                .anyRequest().permitAll());

        // 일반 회원 요청은 CSRF 보호를 유지합니다. 개발용 H2 콘솔만 제외합니다.
        http.csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"));
        http.headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));

        http.formLogin(auth -> auth
                .loginPage("/member/login")
                .loginProcessingUrl("/member/login")
                .defaultSuccessUrl("/member/me", true)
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
