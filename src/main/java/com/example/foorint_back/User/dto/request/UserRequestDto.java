package com.example.foorint_back.User.dto.request;

import com.example.foorint_back.User.enums.LoginType;
import com.example.foorint_back.User.enums.UserRole;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserRequestDto {

    @NotNull(message = "소셜 아이디는 필수입니다.")
    @Schema(description = "소셜 아이디", example = "dkafldal")
    private String socialId;

    @NotNull(message = "이름은 필수입니다.")
    @Schema(description = "이름", example = "스프링")
    private String name;

    @NotNull(message = "이메일은 필수입니다.")
    @Schema(description = "이메일", example = "aaaa@example.com")
    private String email;

    @NotNull(message = "프로필 이미지는 필수입니다.")
    @Schema(description = "프로필 이미지", example = "aaa.png")
    private String profileImgUrl;

    @NotNull(message = "로그인 타입은 필수입니다.")
    @Schema(description = "구글로 로그인했는지 카카오로 했는지 구분값", example = "KAKAO")
    private LoginType loginType;

    @NotNull(message = "유저 타입은 필수입니다.")
    @Schema(description = "USER인지, ADMIN인지 구분값", example = "USER")
    private UserRole userRole;

    @NotNull(message = "FCM 토큰은 필수입니다.")
    @Schema(description = "FCM 토큰", example = "fcmToken")
    private String fcmToken;

    @NotNull(message = "알림 수신 여부는 필수입니다.")
    @Schema(description = "알림 수신 여부", example = "true")
    private Boolean notificationEnabled;
}
