package com.example.foorint_back.CustomerService.controller;

import com.example.foorint_back.Common.response.CommonApiResponse;
import com.example.foorint_back.Common.response.CommonResponse;
import com.example.foorint_back.CustomerService.dto.request.CustomerMessageRequestDto;
import com.example.foorint_back.CustomerService.dto.response.CustomerListResponseDto;
import com.example.foorint_back.CustomerService.dto.response.CustomerMessageResponseDto;
import com.example.foorint_back.CustomerService.entity.CustomerRoom;
import com.example.foorint_back.CustomerService.service.CustomerMessageService;
import com.example.foorint_back.CustomerService.service.CustomerRoomService;
import com.example.foorint_back.User.entity.User;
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
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@SecurityRequirement(name = "BearerAuth")
@RestController
@RequiredArgsConstructor
@RequestMapping("/v3/api/customer")
@Tag(name = "customer service", description = "고객센터 관련 API")
public class CustomerServiceController {
    private final CustomerRoomService customerRoomService;
    private final CustomerMessageService customerMessageService;

    @Operation(summary = "고객센터 채팅방 생성 API (사용자 전용)", description = "고객센터 채팅방을 생성합니다. (사용자 전용)")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "고객센터 채팅방 생성 성공",
            content = @Content(
                schema = @Schema(
                    implementation = CommonResponse.class
                )
            )
        )
    })
    @PostMapping("/room")
    public ResponseEntity<CommonApiResponse<CommonResponse>> generateRoom(
        @Parameter(hidden = true) @AuthenticationPrincipal User user
    ) {
        CustomerRoom customerRoom = customerRoomService.generateRoom(user.getCode());

        CommonResponse responseDto = CommonResponse.builder()
            .code(customerRoom.getCode())
            .userCode(customerRoom.getUser().getCode())
            .build();

        return ResponseEntity.ok(
            CommonApiResponse.<CommonResponse>builder()
                .success(true)
                .message("고객센터 채팅방 생성 성공")
                .data(responseDto)
                .build()
        );
    }

    @Operation(summary = "채팅 메시지 전송 API", description = "메시지를 전송합니다.")
    @MessageMapping("/send/{customerRoomCode}")
    public void sendMessage(
        @DestinationVariable Long customerRoomCode,
        @Payload CustomerMessageRequestDto dto
    ) {
        customerMessageService.sendMessage(customerRoomCode, dto);
    }

    @Operation(summary = "고객센터 채팅방 목록 조회 API (관리자 전용)", description = "고객센터 채팅방 목록을 조회합니다. (관리자 전용)")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "고객센터 채팅방 목록 조회 성공",
            content = @Content(
                schema = @Schema(
                    implementation = CustomerListResponseDto.class
                )
            )
        )
    })
    @GetMapping("/room")
    public ResponseEntity<CommonApiResponse<List<CustomerListResponseDto>>> findByAll(
        @Parameter(hidden = true) @AuthenticationPrincipal User user
    ) {
        List<CustomerListResponseDto> responseDto = customerRoomService.findByAll(user.getCode());

        return ResponseEntity.ok(
            CommonApiResponse.<List<CustomerListResponseDto>>builder()
                .success(true)
                .message("고객센터 채팅방 목록 조회")
                .data(responseDto)
                .build()
        );
    }

    @Operation(summary = "이전 채팅 내용 조회 API", description = "이전 채팅 내용을 조회합니다.")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "이전 채팅 내용 조회 성공",
            content = @Content(
                schema = @Schema(
                    implementation = CustomerMessageResponseDto.class
                )
            )
        )
    })
    @GetMapping("/messages/{customerRoomCode}")
    public ResponseEntity<CommonApiResponse<List<CustomerMessageResponseDto>>> findByCustomerRoomCode(
        @Parameter(hidden = true) @AuthenticationPrincipal User user,
        @PathVariable Long customerRoomCode
    ) {
        List<CustomerMessageResponseDto> responseDto = customerMessageService.findByCustomerRoomCode(user.getCode(), customerRoomCode);

        return ResponseEntity.ok(
            CommonApiResponse.<List<CustomerMessageResponseDto>>builder()
                .success(true)
                .message("이전 채팅 내용 조회 성공")
                .data(responseDto)
                .build()
        );
    }
}
