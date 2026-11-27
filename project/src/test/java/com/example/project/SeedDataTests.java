package com.example.project;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;

// 실제 파일 DB 대신 메모리 DB에 초기 데이터를 넣어 개수와 연결을 확인합니다.
@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:seed-data-test;DB_CLOSE_DELAY=-1",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.defer-datasource-initialization=true",
    "spring.sql.init.mode=always"
})
class SeedDataTests {
    @Autowired JdbcTemplate jdbc;

    @Test void itemsAreDistributedAcrossAllCategoriesAndDemoMembers() {
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM item", Integer.class)).isEqualTo(50);
        assertThat(jdbc.queryForList("SELECT COUNT(*) FROM item GROUP BY category_id", Integer.class))
                .containsExactlyInAnyOrder(10, 8, 8, 8, 8, 8);
        assertThat(jdbc.queryForList("SELECT COUNT(*) FROM item GROUP BY member_id", Integer.class))
                .containsExactly(10, 10, 10, 10, 10);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM item WHERE category_id IS NULL OR member_id IS NULL", Integer.class))
                .isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM review", Integer.class)).isEqualTo(5);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM favorites", Integer.class)).isEqualTo(7);
    }
}
