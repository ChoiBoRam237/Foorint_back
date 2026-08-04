package com.example.foorint_back.User.controller;

import com.example.foorint_back.Common.response.CommonApiResponse;
import com.example.foorint_back.User.dto.response.UserDetailResponseDto;
import com.example.foorint_back.User.dto.response.UserImgResponseDto;
import com.example.foorint_back.User.dto.response.UserLocationResponseDto;
import com.example.foorint_back.User.entity.User;
import com.example.foorint_back.User.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@SecurityRequirement(name = "BearerAuth")
@RestController
@RequiredArgsConstructor
@RequestMapping("/v3/api/user")
@Tag(name = "User", description = "유저 관련 API")
public class UserController {
    private final UserService userService;

    @Operation(summary = "특정 유저 정보 조회 API", description = "특정 유저 정보를 조회합니다.")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "특정 유저 정보 조회 성공",
            content = @Content(
                schema = @Schema(
                    implementation = UserDetailResponseDto.class
                )
            )
        )
    })
    @GetMapping("/{userCode}")
    public ResponseEntity<CommonApiResponse<UserDetailResponseDto>> findByUserCode(@PathVariable Long userCode) {
        UserDetailResponseDto responseDto = userService.findByUserCode(userCode);

        return ResponseEntity.ok(
            CommonApiResponse.<UserDetailResponseDto>builder()
                .success(true)
                .message("특정 유저 정보 조회 성공")
                .data(responseDto)
                .build()
        );
    }

    @Operation(summary = "여행 장소 목록 조회 API", description = "내가 여행한 여행 장소 목록을 조회합니다.")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "여행 장소 목록 조회 성공",
            content = @Content(
                schema = @Schema(
                    implementation = UserLocationResponseDto.class
                )
            )
        )
    })
    @GetMapping("/location")
    public ResponseEntity<CommonApiResponse<List<UserLocationResponseDto>>> findLocationByUserCode(
        @Parameter(hidden = true) @AuthenticationPrincipal User user,
        @RequestParam(defaultValue = "-1") Integer year
    ) {
        List<UserLocationResponseDto> responseDto = userService.findLocationByUserCode(user.getCode(), year);

        return ResponseEntity.ok(
            CommonApiResponse.<List<UserLocationResponseDto>>builder()
                .success(true)
                .message("여행 장소 목록 조회 성공")
                .data(responseDto)
                .build()
        );
    }

    @Operation(summary = "업로드한 이미지 목록 조회 API", description = "내가 업로드한 이미지 목록을 조회합니다.")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "업로드한 이미지 목록 조회 성공",
            content = @Content(
                schema = @Schema(
                    implementation = UserImgResponseDto.class
                )
            )
        )
    })
    @GetMapping("/images")
    public ResponseEntity<CommonApiResponse<List<UserImgResponseDto>>> findImgByUserCode(
        @Parameter(hidden = true) @AuthenticationPrincipal User user,
        @RequestParam(defaultValue = "-1") Integer year
    ) {
        List<UserImgResponseDto> responseDto = userService.findImgByUserCode(user.getCode(), year);

        return ResponseEntity.ok(
            CommonApiResponse.<List<UserImgResponseDto>>builder()
                .success(true)
                .message("업로드한 이미지 목록 조회 성공")
                .data(responseDto)
                .build()
        );
    }

    @Operation(summary = "푸시 알림 수신 여부 업데이트 API", description = "푸시 알림 수신 여부 업데이트를 합니다.")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "푸시 알림 수신 여부 업데이트 성공"
        )
    })
    @PatchMapping("/update/notification")
    public ResponseEntity<CommonApiResponse<?>> updateNotificationEnabled(
        @Parameter(hidden = true) @AuthenticationPrincipal User user,
        @RequestParam(defaultValue = "false") Boolean notificationEnabled
    ) {
        userService.updateNotificationEnabled(user.getCode(), notificationEnabled);

        return ResponseEntity.ok(
            CommonApiResponse.builder()
                .success(true)
                .message("푸시 알림 수신 여부 업데이트 성공")
                .build()
        );
    }


    @Operation(summary = "계정 탈퇴 API", description = "계정 탈퇴를 할 경우 유저와 관련된 모든 정보는 삭제됩니다.")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "계정 탈퇴 성공"
        )
    })
    @DeleteMapping("/{userCode}")
    public ResponseEntity<CommonApiResponse<?>> deleteByUserCode(@PathVariable Long userCode) {
        userService.deleteByUserCode(userCode);

        return ResponseEntity.ok(
            CommonApiResponse.builder()
                .success(true)
                .message("계정 탈퇴 성공")
                .build()
        );
    }
}
