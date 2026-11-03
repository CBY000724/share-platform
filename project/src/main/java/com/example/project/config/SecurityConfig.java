package com.example.project.config;

import com.example.project.member.service.MemberPasswordEncoder;
import com.example.project.member.service.PasswordHasher;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.multipart.support.MultipartFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder(PasswordHasher legacyPasswords) {
        // 새 비밀번호는 BCrypt, 기존 PBKDF2 비밀번호는 이전 방식으로 검증합니다.
        BCryptPasswordEncoder bcrypt = new BCryptPasswordEncoder();
        return new MemberPasswordEncoder(bcrypt, legacyPasswords);
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        // 회원 기능과 개발용 콘솔에만 적용하여 다른 팀원의 접근 규칙은 바꾸지 않습니다.
        http.securityMatcher("/member/**", "/h2-console/**", "/css/**");

        http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/member/signup", "/member/login", "/css/**", "/h2-console/**").permitAll()
                .requestMatchers("/member/me/**").authenticated()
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
