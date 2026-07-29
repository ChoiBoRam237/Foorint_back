package com.example.foorint_back.FootPrint.controller;

import com.example.foorint_back.Common.response.CommonApiResponse;
import com.example.foorint_back.Common.response.CommonResponse;
import com.example.foorint_back.FootPrint.dto.request.FootPrintRequestDto;
import com.example.foorint_back.FootPrint.dto.response.*;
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

import java.time.OffsetDateTime;
import java.util.List;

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
                    implementation = CommonResponse.class
                )
            )
        )
    })
    @PostMapping(value = "", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CommonApiResponse<CommonResponse>> postGenerateFoorint(
        @Parameter(hidden = true) @AuthenticationPrincipal User user,
        @ModelAttribute FootPrintRequestDto dto
    ) {
        FootPrint footPrint = footPrintService.generateFoorint(user.getCode(), dto);

        CommonResponse responseDto = CommonResponse.builder()
            .code(footPrint.getCode())
            .userCode(footPrint.getUser().getCode())
            .build();

        return ResponseEntity.ok(
            CommonApiResponse.<CommonResponse>builder()
                .success(true)
                .message("발자국 생성 성공")
                .data(responseDto)
                .build()
        );
    }

    @Operation(summary = "발자국 목록 조회 API", description = "발자국 목록을 조회합니다.")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "발자국 목록 조회 성공",
            content = @Content(
                schema = @Schema(
                    implementation = FootPrintResponseDto.class
                )
            )
        )
    })
    @GetMapping("")
    public ResponseEntity<CommonApiResponse<List<FootPrintResponseDto>>> findByUserCode(
        @Parameter(hidden = true) @AuthenticationPrincipal User user,
        @RequestParam(defaultValue = "-1") Integer year,
        @RequestParam(defaultValue = "-1") Integer categoryCode,
        @RequestParam(defaultValue = "") String keyword
    ) {
        List<FootPrintResponseDto> responseDto = footPrintService.findByUserCode(user.getCode(), year, categoryCode, keyword);

        return ResponseEntity.ok(
            CommonApiResponse.<List<FootPrintResponseDto>>builder()
                .success(true)
                .message("발자국 목록 조회 성공")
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
    public ResponseEntity<CommonApiResponse<FootPrintDetailResponseDto>> findByFootPrintCode(
        @Parameter(hidden = true) @AuthenticationPrincipal User user,
        @PathVariable Long footPrintCode
    ) {
        FootPrintDetailResponseDto responseDto = footPrintService.findByFootPrintCode(user.getCode(), footPrintCode);

        return ResponseEntity.ok(
            CommonApiResponse.<FootPrintDetailResponseDto>builder()
                .success(true)
                .message("특정 발자국 조회 성공")
                .data(responseDto)
                .build()
        );
    }

    @Operation(summary = "년도 목록 조회 API", description = "내가 발자국을 업로드한 년도 리스트를 조회합니다.")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "년도 목록 조회 성공",
            content = @Content(
                schema = @Schema(
                    implementation = YearResponseDto.class
                )
            )
        )
    })
    @GetMapping("/year")
    public ResponseEntity<CommonApiResponse<List<YearResponseDto>>> findYearListByUserCode(@Parameter(hidden = true) @AuthenticationPrincipal User user) {
        List<YearResponseDto> responseDto = footPrintService.findYearListByUserCode(user.getCode());

        return ResponseEntity.ok(
            CommonApiResponse.<List<YearResponseDto>>builder()
                .success(true)
                .message("년도 목록 조회")
                .data(responseDto)
                .build()
        );
    }

    @Operation(summary = "월별 발자국 목록 조회 API", description = "월별 발자국 목록을 조회합니다.")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "월별 발자국 목록 조회 성공",
            content = @Content(
                schema = @Schema(
                    implementation = FootPrintMonthResponseDto.class
                )
            )
        )
    })
    @GetMapping("/month")
    public ResponseEntity<CommonApiResponse<List<FootPrintMonthResponseDto>>> findByMonth(
        @Parameter(hidden = true) @AuthenticationPrincipal User user,
        @RequestParam OffsetDateTime startDate
    ) {
        List<FootPrintMonthResponseDto> responseDto = footPrintService.findByMonth(user.getCode(), startDate);

        return ResponseEntity.ok(
            CommonApiResponse.<List<FootPrintMonthResponseDto>>builder()
                .success(true)
                .message("월별 발자국 목록 조회 성공")
                .data(responseDto)
                .build()
        );
    }

    @Operation(summary = "일별 발자국 목록 조회 API", description = "일별 발자국 목록을 조회합니다.")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "일별 발자국 목록 조회 성공",
            content = @Content(
                schema = @Schema(
                    implementation = FootPrintDayResponseDto.class
                )
            )
        )
    })
    @GetMapping("/day")
    public ResponseEntity<CommonApiResponse<List<FootPrintDayResponseDto>>> findByDay(
        @Parameter(hidden = true) @AuthenticationPrincipal User user,
        @RequestParam OffsetDateTime startDate
    ) {
        List<FootPrintDayResponseDto> responseDto = footPrintService.findByDay(user.getCode(), startDate);

        return ResponseEntity.ok(
            CommonApiResponse.<List<FootPrintDayResponseDto>>builder()
                .success(true)
                .message("일별 발자국 목록 조회 성공")
                .data(responseDto)
                .build()
        );
    }

    @Operation(summary = "발자국 수정 API", description = "특정 발자국을 수정합니다.")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "발자국 수정 성공",
            content = @Content(
                schema = @Schema(
                    implementation = CommonResponse.class
                )
            )
        )
    })
    @PatchMapping(value = "/update", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CommonApiResponse<CommonResponse>> updateByFootPrintCode(
        @RequestParam Long footPrintCode,
        @ModelAttribute FootPrintRequestDto dto,
        @RequestParam(required = false) List<Long> removeImgCodeList
    ) {
        CommonResponse responseDto = footPrintService.updateByFootPrintCode(footPrintCode, dto, removeImgCodeList);

        return ResponseEntity.ok(
            CommonApiResponse.<CommonResponse>builder()
                .success(true)
                .message("발자국 수정 성공")
                .data(responseDto)
                .build()
        );
    }

    @Operation(summary = "발자국 삭제 API", description = "특정 발자국을 삭제합니다.")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "발자국 삭제 성공"
        )
    })
    @DeleteMapping("/{footPrintCode}")
    public ResponseEntity<CommonApiResponse<?>> deleteByFootPrintCode(@PathVariable Long footPrintCode) {
        footPrintService.deleteByFootPrintCode(footPrintCode);

        return ResponseEntity.ok(
            CommonApiResponse.builder()
                .success(true)
                .message("발자국 삭제 성공")
                .build()
        );
    }
}
