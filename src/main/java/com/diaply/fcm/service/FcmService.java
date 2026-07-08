package com.diaply.fcm.service;

import com.diaply.common.util.IdGenerator;
import com.diaply.fcm.entity.FcmToken;
import com.diaply.fcm.repository.FcmTokenRepository;
import com.google.firebase.FirebaseApp;
import com.google.firebase.messaging.BatchResponse;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.MulticastMessage;
import com.google.firebase.messaging.Notification;
import com.google.firebase.messaging.SendResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class FcmService {

  private final FcmTokenRepository fcmTokenRepository;

  @Transactional
  public void registerToken(String userId, String token) {
    if (fcmTokenRepository.existsByToken(token)) return;
    fcmTokenRepository.save(FcmToken.builder()
        .id(IdGenerator.generate())
        .userId(userId)
        .token(token)
        .build());
  }

  @Transactional
  public void deleteToken(String token) {
    fcmTokenRepository.deleteByToken(token);
  }

  public void sendToUser(String userId, String title, String body) {
    if (FirebaseApp.getApps().isEmpty()) return;
    List<FcmToken> tokens = fcmTokenRepository.findByUserId(userId);
    if (tokens.isEmpty()) return;

    List<String> tokenStrings = tokens.stream().map(FcmToken::getToken).toList();

    MulticastMessage msg = MulticastMessage.builder()
        .setNotification(Notification.builder().setTitle(title).setBody(body).build())
        .addAllTokens(tokenStrings)
        .build();
    try {
      BatchResponse response = FirebaseMessaging.getInstance().sendEachForMulticast(msg);
      List<SendResponse> responses = response.getResponses();
      for (int i = 0; i < responses.size(); i++) {
        if (!responses.get(i).isSuccessful()) {
          String errMsg = responses.get(i).getException() != null
              ? responses.get(i).getException().getMessage() : "unknown";
          log.warn("FCM 전송 실패 (토큰: {}): {}", tokenStrings.get(i), errMsg);
          if (errMsg != null && errMsg.contains("registration-token-not-registered")) {
            fcmTokenRepository.deleteByToken(tokenStrings.get(i));
          }
        }
      }
    } catch (Exception e) {
      log.error("FCM 멀티캐스트 발송 오류: {}", e.getMessage());
    }
  }
}
