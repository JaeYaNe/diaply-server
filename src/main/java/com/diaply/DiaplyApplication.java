package com.diaply;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import java.util.TimeZone;

@SpringBootApplication
@EnableJpaAuditing
public class DiaplyApplication {

  public static void main(String[] args) {
    // 호스트(UTC)와 무관하게 서비스 시간대를 KST로 고정
    TimeZone.setDefault(TimeZone.getTimeZone("Asia/Seoul"));
    Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
    dotenv.entries().forEach(e -> System.setProperty(e.getKey(), e.getValue()));

    SpringApplication.run(DiaplyApplication.class, args);
  }
}
