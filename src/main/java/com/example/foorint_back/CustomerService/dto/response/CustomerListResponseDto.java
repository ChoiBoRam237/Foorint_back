package com.example.foorint_back.CustomerService.dto.response;

import com.example.foorint_back.User.dto.response.UserResponseDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class CustomerListResponseDto {

    @Schema(name = "code", example = "1")
    private Long code;

    @Schema(name = "user")
    private UserResponseDto user;

    @Schema(name = "lastMessage", example = "마지막 메시지")
    private String lastMessage; // 마지막 메시지

    @Schema(name = "lastMessageCreatedAt", example = "2026.07.30")
    private LocalDateTime lastMessageCreatedAt; // 마지막 메시지 보낸 시각

    @Schema(name = "unreadMessageCount", example = "2")
    private Long unreadMessageCount; // 안읽은 메시지 갯수
}
