package com.diaply.common.util;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.Set;

public class IdGenerator {

  private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
  // 사진 URL 경로에 ID 가 들어가므로 일련번호 대신 추측하기 어려운 난수를 쓴다.
  private static final SecureRandom RANDOM = new SecureRandom();

  private static String currentSecond = "";
  private static final Set<Integer> usedThisSecond = new HashSet<>();

  /**
   * yyyyMMddHHmmss(14) + 난수 6자리 = 20자.
   *
   * <p>JPA save 는 같은 ID 가 있으면 에러 없이 덮어쓰므로, 같은 초에 이미 낸 난수는 다시 뽑는다.
   * shortcut: 프로세스 안에서만 중복을 막는다. API 인스턴스가 2대 이상이면 DB 시퀀스나 UUID 로 바꾼다.
   */
  public static synchronized String generate() {
    String ts = LocalDateTime.now().format(FMT);
    if (!ts.equals(currentSecond)) {
      currentSecond = ts;
      usedThisSecond.clear();
    }
    int rand;
    do {
      rand = RANDOM.nextInt(1_000_000);
    } while (!usedThisSecond.add(rand));
    return ts + String.format("%06d", rand);
  }

  private IdGenerator() {}
}
