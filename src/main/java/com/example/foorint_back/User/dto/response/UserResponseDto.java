package com.example.foorint_back.User.dto.response;

import com.example.foorint_back.User.enums.LoginType;
import com.example.foorint_back.User.enums.UserType;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserResponseDto {

    @Schema(name = "accessToken", example = "accessToken")
    private String accessToken;

    @Schema(name = "refreshToken", example = "refreshToken")
    private String refreshToken;

    @Schema(name = "code", example = "1")
    private Long code;

    @Schema(name = "name", example = "홍길동")
    private String name;

    @Schema(name = "email", example = "abc@example.com")
    private String email;

    @Schema(name = "profileImgUrl", example = "aaa.png")
    private String profileImgUrl;

    @Schema(name = "loginType", example = "KAKAO")
    private LoginType loginType; // 구글로 로그인 했는지 카카오로 했는지 구분값

    @Schema(name = "userType", example = "USER")
    private UserType userType; // USER, ADMIN 구분값

    @Schema(name = "customerServiceCode", example = "1")
    private Long customerServiceCode; // 고객센터 채팅방 코드
}
