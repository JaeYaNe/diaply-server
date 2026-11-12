package com.diaply.group;

import com.diaply.auth.service.LoginAttemptService;
import com.diaply.common.exception.CustomException;
import com.diaply.common.exception.ErrorCode;
import com.diaply.group.controller.GroupController;
import com.diaply.group.dto.GroupPreviewResponse;
import com.diaply.group.service.GroupService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;

/** 초대 코드는 6자리 숫자다. 대입하면 남의 비공개 그룹에 들어갈 수 있으므로 틀린 시도를 제한한다. */
@ExtendWith(MockitoExtension.class)
class JoinCodeGuessLimitTest {

  @Mock GroupService groupService;

  private final LoginAttemptService attempts = new LoginAttemptService();

  private MockHttpServletRequest from(String ip) {
    MockHttpServletRequest req = new MockHttpServletRequest();
    req.setRemoteAddr(ip);
    return req;
  }

  @Test
  void 틀린_코드를_10번_넘기면_맞는_코드도_막힌다() {
    GroupController controller = new GroupController(groupService, attempts);
    given(groupService.previewByCode(anyString())).willAnswer(inv -> {
      if (inv.getArgument(0).equals("111111")) return new GroupPreviewResponse("g", "우리 그룹", 3);
      throw new CustomException(ErrorCode.INVALID_INVITE_CODE);
    });

    for (int i = 0; i < 9; i++) {
      String code = String.format("%06d", i);
      assertThatThrownBy(() -> controller.preview(code, from("1.2.3.4"))).isInstanceOf(CustomException.class);
    }
    // 성공해도 카운트를 지우지 않는다(자기 그룹 코드를 섞어 넣는 우회 차단)
    controller.preview("111111", from("1.2.3.4"));
    assertThatThrownBy(() -> controller.preview("000009", from("1.2.3.4"))).isInstanceOf(CustomException.class);

    assertThatThrownBy(() -> controller.preview("111111", from("1.2.3.4")))
        .isInstanceOf(CustomException.class)
        .extracting("code").isEqualTo(ErrorCode.LOGIN_ATTEMPTS_EXCEEDED.getCode());
    // 다른 IP 는 영향 없음
    controller.preview("111111", from("5.6.7.8"));
  }
}
