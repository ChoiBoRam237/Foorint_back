package com.example.foorint_back.FcmToken.service;

import com.example.foorint_back.User.entity.User;
import com.example.foorint_back.User.repository.UserRepository;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
@RequiredArgsConstructor
public class FcmTokenService {
    private final UserRepository userRepository;

    @Transactional // 알림 보내기 Service
    public void send(String token, String title, String body) {
        Message message = Message.builder()
            .setToken(token)
            .setNotification(
                Notification.builder()
                    .setTitle(title)
                    .setBody(body)
                    .build()
            )
            .build();

        try {
            FirebaseMessaging.getInstance().send(message);
        } catch (FirebaseMessagingException e) {
            throw new RuntimeException(e);
        }
    }

    @Transactional // FCM 토큰 조회 Service
    public String getFcmToken(Long userCode) {
        User user = userRepository.findById(userCode)
            .orElse(null);

        return Objects.requireNonNull(user).getFcmToken();
    }
}
