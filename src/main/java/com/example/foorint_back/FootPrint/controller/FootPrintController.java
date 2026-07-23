package com.example.foorint_back.FootPrint.controller;

import com.example.foorint_back.Common.response.CommonApiResponse;
import com.example.foorint_back.Common.response.CommonCreateResponse;
import com.example.foorint_back.FootPrint.dto.request.FootPrintRequestDto;
import com.example.foorint_back.FootPrint.dto.response.FootPrintDetailResponseDto;
import com.example.foorint_back.FootPrint.entity.FootPrint;
import com.example.foorint_back.FootPrint.service.FootPrintService;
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
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@SecurityRequirement(name = "BearerAuth")
@RestController
@RequiredArgsConstructor
@RequestMapping("/v3/api/foorint")
@Tag(name = "Foot Print", description = "발자국 관련 API")
public class FootPrintController {
    private final FootPrintService footPrintService;

    @Operation(summary = "발자국 생성 API", description = "발자국을 생성합니다.")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "발자국 생성 성공",
            content = @Content(
                schema = @Schema(
                    implementation = CommonCreateResponse.class
                )
            )
        )
    })
    @PostMapping(value = "", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CommonApiResponse<CommonCreateResponse>> postGenerateFoorint(
        @Parameter(hidden = true) @AuthenticationPrincipal User user,
        @ModelAttribute FootPrintRequestDto dto
    ) {
        FootPrint footPrint = footPrintService.generateFoorint(user.getCode(), dto);

        CommonCreateResponse responseDto = CommonCreateResponse.builder()
            .code(footPrint.getCode())
            .userCode(footPrint.getUser().getCode())
            .build();

        return ResponseEntity.ok(
            CommonApiResponse.<CommonCreateResponse>builder()
                .success(true)
                .message("발자국 생성 성공")
                .data(responseDto)
                .build()
        );
    }

    @Operation(summary = "특정 발자국 조회 API", description = "특정 발자국을 조회합니다.")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "특정 발자국 조회 성공",
            content = @Content(
                schema = @Schema(
                    implementation = FootPrintDetailResponseDto.class
                )
            )
        )
    })
    @GetMapping("/{footPrintCode}")
    public ResponseEntity<CommonApiResponse<FootPrintDetailResponseDto>> findByFootPrintCode(@PathVariable Long footPrintCode) {
        FootPrintDetailResponseDto responseDto = footPrintService.findByFootPrintCode(footPrintCode);

        return ResponseEntity.ok(
            CommonApiResponse.<FootPrintDetailResponseDto>builder()
                .success(true)
                .message("특정 발자국 조회 성공")
                .data(responseDto)
                .build()
        );
    }
}
