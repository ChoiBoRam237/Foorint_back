package com.example.foorint_back.Login.service;

import com.example.foorint_back.Login.dto.response.GoogleUserInfoResponseDto;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
@RequiredArgsConstructor
public class GoogleService {

    @Value("${google.client_id}")
    private String clientId;

    public GoogleUserInfoResponseDto getUserInfo(String idTokenString) throws Exception {
        GoogleIdTokenVerifier verifier =
            new GoogleIdTokenVerifier.Builder(
                new NetHttpTransport(),
                GsonFactory.getDefaultInstance())
                .setAudience(Collections.singletonList(clientId))
                .build();

        GoogleIdToken idToken = verifier.verify(idTokenString);

        if (idToken == null) {
            throw new RuntimeException("유효하지 않은 Google ID Token입니다.");
        }

        GoogleIdToken.Payload payload = idToken.getPayload();

        return GoogleUserInfoResponseDto.builder()
            .googleId(payload.getSubject())
            .email(payload.getEmail())
            .name((String) payload.get("name"))
            .picture((String) payload.get("picture"))
            .build();
    }
}
