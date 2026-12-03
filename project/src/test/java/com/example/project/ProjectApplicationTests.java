package com.example.project;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// 실행 확인 테스트는 예시 데이터 없이 메모리 DB의 JPA 테이블로 시작합니다.
// data.sql 자체의 검증은 SeedDataTests에서 따로 수행합니다.
@SpringBootTest(properties = "spring.sql.init.mode=never")
class ProjectApplicationTests {

    @Test
    void contextLoads() {
    }

}
