package com.example.project;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;
import static org.assertj.core.api.Assertions.assertThat;

class PersistentDatabaseTests {
    @TempDir Path directory;

    @Test
    void recordsSurviveRestartWithoutReseedingOrResettingIds() {
        String url = "jdbc:h2:file:" + directory.resolve("restart-test").toString().replace('\\', '/');
        long originalCount;
        try (ConfigurableApplicationContext context = start(url)) {
            JdbcTemplate jdbc = context.getBean(JdbcTemplate.class);
            originalCount = jdbc.queryForObject("SELECT COUNT(*) FROM member", Long.class);
            assertThat(originalCount).isPositive();
            jdbc.update("UPDATE member SET road_address = 'preserved address' WHERE id = 1");
            jdbc.update("INSERT INTO member (username, password_hash, name, email, permanently_suspended) "
                    + "VALUES ('restart_user', 'hash', 'restart', 'restart@example.com', false)");
        }
        try (ConfigurableApplicationContext context = start(url)) {
            JdbcTemplate jdbc = context.getBean(JdbcTemplate.class);
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM member", Long.class)).isEqualTo(originalCount + 1);
            assertThat(jdbc.queryForObject("SELECT road_address FROM member WHERE id = 1", String.class))
                    .isEqualTo("preserved address");
            jdbc.update("INSERT INTO member (username, password_hash, name, email, permanently_suspended) "
                    + "VALUES ('after_restart', 'hash', 'after', 'after@example.com', false)");
            assertThat(jdbc.queryForObject("SELECT id FROM member WHERE username = 'after_restart'", Long.class))
                    .isGreaterThan(jdbc.queryForObject("SELECT id FROM member WHERE username = 'restart_user'", Long.class));
        }
    }

    private ConfigurableApplicationContext start(String url) {
        return new SpringApplicationBuilder(ProjectApplication.class).run(
                "--spring.datasource.url=" + url,
                "--spring.jpa.hibernate.ddl-auto=update",
                "--spring.jpa.show-sql=false",
                "--spring.sql.init.mode=never",
                "--app.demo-data.enabled=true",
                "--spring.h2.console.enabled=false",
                "--server.port=0");
    }
}
