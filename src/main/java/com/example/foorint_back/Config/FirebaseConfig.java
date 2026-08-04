package com.example.foorint_back.Config;

import com.google.api.client.http.HttpTransport;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;

@Configuration
public class FirebaseConfig {
    @PostConstruct
    public void initialize() {
        try {
            // 디버그 로깅 설정
            System.setProperty("org.apache.commons.logging.Log", "org.apache.commons.logging.impl.SimpleLog");
            System.setProperty("org.apache.commons.logging.simplelog.showlogname", "true");
            System.setProperty("org.apache.commons.logging.simplelog.log.com.google.api.client", "debug");

            ClassPathResource resource = new ClassPathResource("firebase-adminsdk.json");

            try (InputStream serviceAccount = resource.getInputStream()) {
                // GZIP 디코딩 관련 안정성이 확보된 NetHttpTransport 명시적 생성
                HttpTransport httpTransport = new NetHttpTransport.Builder().build();

                FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                    .setProjectId("foorint-43915")
                    .setHttpTransport(httpTransport) // HttpTransport 명시적 지정
                    .build();

                if (FirebaseApp.getApps().isEmpty()) {
                    FirebaseApp.initializeApp(options);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Firebase 초기화 오류", e);
        }
    }
}
