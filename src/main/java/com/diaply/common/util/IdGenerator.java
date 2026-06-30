package com.diaply.common.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

public class IdGenerator {

  private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

  /** yyyyMMddHHmmss(14) + random 6자리 = 20자 */
  public static String generate() {
    String ts = LocalDateTime.now().format(FMT);
    String rand = String.format("%06d", ThreadLocalRandom.current().nextInt(1_000_000));
    return ts + rand;
  }

  private IdGenerator() {}
}
