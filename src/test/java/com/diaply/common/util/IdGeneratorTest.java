package com.diaply.common.util;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class IdGeneratorTest {

  // JPA save 는 같은 ID 면 에러 없이 덮어쓴다. 같은 초에 수천 개를 만들어도 겹치면 안 된다.
  @Test
  void 짧은_시간에_많이_만들어도_겹치지_않는다() {
    Set<String> ids = new HashSet<>();
    for (int i = 0; i < 50_000; i++) ids.add(IdGenerator.generate());

    assertThat(ids).hasSize(50_000);
    assertThat(ids).allMatch(id -> id.length() == 20);
  }
}
