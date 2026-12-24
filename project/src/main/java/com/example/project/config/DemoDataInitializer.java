package com.example.project.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.demo-data.enabled", havingValue = "true")
public class DemoDataInitializer implements ApplicationRunner {
    private final JdbcTemplate jdbc;

    // 기존 회원이나 카테고리가 있으면 data.sql을 다시 실행하지 않습니다.
    // 예시 주소 UPDATE와 ID 초기화도 재실행하지 않아 실제 사용 데이터를 보호합니다.
    @Override
    @Transactional
    public void run(ApplicationArguments args) throws Exception {
        Long members = jdbc.queryForObject("SELECT COUNT(*) FROM member", Long.class);
        Long categories = jdbc.queryForObject("SELECT COUNT(*) FROM category", Long.class);
        if (members > 0 || categories > 0) {
            return;
        }
        ResourceDatabasePopulator script = new ResourceDatabasePopulator(new ClassPathResource("data.sql"));
        script.setSqlScriptEncoding("UTF-8");
        // 현재 트랜잭션의 연결을 사용해 예시 데이터를 등록합니다.
        jdbc.execute((org.springframework.jdbc.core.ConnectionCallback<Void>) connection -> {
            script.populate(connection);
            return null;
        });
    }
}
