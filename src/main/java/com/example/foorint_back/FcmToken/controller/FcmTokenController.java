package com.example.foorint_back.FcmToken.controller;

import com.example.foorint_back.Common.exception.CustomException;
import com.example.foorint_back.Common.exception.ErrorCode;
import com.example.foorint_back.Common.response.CommonApiResponse;
import com.example.foorint_back.FcmToken.service.FcmTokenService;
import com.example.foorint_back.User.entity.User;
import com.example.foorint_back.User.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@SecurityRequirement(name = "BearerAuth")
@RestController
@RequiredArgsConstructor
@RequestMapping("/v3/api/fcm/token")
@Tag(name = "FCM Token", description = "FCM Token 관련 API")
public class FcmTokenController {
    private final UserRepository userRepository;
    private final FcmTokenService fcmTokenService;

    @Operation(summary = "푸시 알림 보내기 API (테스트용)", description = "푸시 알림을 보냅니다. (테스트용)")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "푸시 알림 보내기 성공"
        )
    })
    @PostMapping("/send")
    public ResponseEntity<CommonApiResponse<?>> sendPush(
        @Parameter(hidden = true) @AuthenticationPrincipal User user,
        @RequestParam String title,
        @RequestParam String body
    ) {
        User userInfo = userRepository.findById(user.getCode())
            .orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));
        fcmTokenService.send(userInfo.getFcmToken(), title, body);

        return ResponseEntity.ok(
            CommonApiResponse.builder()
                .success(true)
                .message("푸시 알림 보내기 성공")
                .build()
        );
    }
}
