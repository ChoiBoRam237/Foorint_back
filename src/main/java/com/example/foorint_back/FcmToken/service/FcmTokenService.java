package com.example.foorint_back.FcmToken.service;

import com.example.foorint_back.User.entity.User;
import com.example.foorint_back.User.repository.UserRepository;
import com.google.firebase.messaging.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class FcmTokenService {
    private final UserRepository userRepository;

    // 알림 보내기 Service
    public void send(String token, String title, String body) {
        // 1. 토큰 유효성 검증 (빈 값 체크)
        if (!StringUtils.hasText(token)) {
            log.error("FCM 토큰이 비어있어 푸시 알림을 전송하지 않습니다.");
            return;
        }

        Message message = Message.builder()
            .setToken(token)
            .setNotification(
                Notification.builder()
                    .setTitle(title)
                    .setBody(body)
                    .build()
            )
            .setAndroidConfig(
                AndroidConfig.builder()
                    .setPriority(AndroidConfig.Priority.HIGH)
                    .build()
            )
            .build();

        try {
            String response = FirebaseMessaging.getInstance().send(message);
            log.info("FCM 푸시 전송 성공: {}", response);
        } catch (FirebaseMessagingException e) {
            log.error("FCM 전송 실패 [ErrorCode: {}, MessagingErrorCode: {}]: {}",
                    e.getErrorCode(), e.getMessagingErrorCode(), e.getMessage());

            // 만료되거나 유효하지 않은 토큰인 경우 (필요 시 DB에서 토큰 삭제 처리 로직 추가 가능)
            if (e.getMessagingErrorCode() == MessagingErrorCode.UNREGISTERED ||
                    e.getMessagingErrorCode() == MessagingErrorCode.INVALID_ARGUMENT) {
                log.error("유효하지 않은 FCM 토큰입니다. 토큰을 갱신하거나 삭제하세요: {}", token);
            }

            throw new RuntimeException("FCM 알림 전송 실패: " + e.getMessage(), e);
        }
    }

    @Transactional // FCM 토큰 조회 Service
    public String getFcmToken(Long userCode) {
        User user = userRepository.findById(userCode)
            .orElse(null);

        return Objects.requireNonNull(user).getFcmToken();
    }
}
