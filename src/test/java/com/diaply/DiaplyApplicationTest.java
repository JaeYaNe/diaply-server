package com.diaply;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "DB_HOST=localhost",
    "DB_PORT=3306",
    "DB_NAME=diaply_test",
    "DB_USERNAME=diaply_user",
    "DB_PASSWORD=diaply_password",
    "JWT_SECRET=test-secret-key-minimum-256-bits-for-testing-purposes-only",
    "GROK_API_KEY=test-key",
    "AWS_ACCESS_KEY=test",
    "AWS_SECRET_KEY=test",
    "AWS_S3_BUCKET=test",
    "AWS_REGION=ap-northeast-2"
})
class DiaplyApplicationTest {

  @Test
  void contextLoads() {
  }
}
