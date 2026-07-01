package com.diaply.fcm.service;

import com.diaply.common.util.IdGenerator;
import com.diaply.fcm.entity.FcmToken;
import com.diaply.fcm.repository.FcmTokenRepository;
import com.google.firebase.FirebaseApp;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;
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
    for (FcmToken ft : tokens) {
      try {
        Message msg = Message.builder()
            .setNotification(Notification.builder().setTitle(title).setBody(body).build())
            .setToken(ft.getToken())
            .build();
        FirebaseMessaging.getInstance().send(msg);
      } catch (Exception e) {
        log.warn("FCM 전송 실패 (토큰: {}): {}", ft.getToken(), e.getMessage());
        // 유효하지 않은 토큰 정리
        if (e.getMessage() != null && e.getMessage().contains("registration-token-not-registered")) {
          fcmTokenRepository.deleteByToken(ft.getToken());
        }
      }
    }
  }
}
