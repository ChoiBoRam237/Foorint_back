package com.example.foorint_back.Login.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.*;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class KakaoRequestDto {

    @NotNull(message = "accessToken은 필수입니다.")
    @Schema(name = "accessToken", example = "dfagadgda")
    String accessToken;

    @NotNull(message = "FCM 토큰은 필수입니다.")
    @Schema(description = "FCM 토큰", example = "fcmToken")
    private String fcmToken;
}
