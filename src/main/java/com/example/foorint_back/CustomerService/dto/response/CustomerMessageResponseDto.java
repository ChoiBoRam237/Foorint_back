package com.example.foorint_back.CustomerService.dto.response;

import com.example.foorint_back.User.dto.response.UserResponseDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class CustomerMessageResponseDto {

    @Schema(name = "code", example = "1")
    private Long code;

    @Schema(name = "user")
    private UserResponseDto user;

    @Schema(name = "message", example = "메시지입니다")
    private String message; // 메시지

    @Schema(name = "createdAt", example = "2026.07.30")
    private LocalDateTime createdAt; // 메시지 보낸 시각
}
