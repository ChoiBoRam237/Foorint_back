package com.example.foorint_back.Category.controller;

import com.example.foorint_back.Category.dto.request.CategoryRequestDto;
import com.example.foorint_back.Category.dto.response.CategoryResponseDto;
import com.example.foorint_back.Category.entity.Category;
import com.example.foorint_back.Category.service.CategoryService;
import com.example.foorint_back.Common.response.CommonApiResponse;
import com.example.foorint_back.Common.response.CommonCreateResponse;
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
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@SecurityRequirement(name = "BearerAuth")
@RestController
@RequiredArgsConstructor
@RequestMapping("/v3/api/category")
@Tag(name = "Category", description = "카테고리 관련 API")
public class CategoryController {
    private final CategoryService categoryService;

    @Operation(summary = "카테고리 생성 API", description = "카테고리를 생성합니다.")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "카테고리 생성 성공",
            content = @Content(
                schema = @Schema(
                    implementation = CommonCreateResponse.class
                )
            )
        )
    })
    @PostMapping("")
    public ResponseEntity<CommonApiResponse<CommonCreateResponse>> postGenerateCategory(
        @Parameter(hidden = true) @AuthenticationPrincipal User user,
        @RequestBody CategoryRequestDto dto
    ) {
        Category category = categoryService.generateCategory(user.getCode(), dto);

        CommonCreateResponse responseDto = CommonCreateResponse.builder()
            .code(category.getCode())
            .userCode(category.getUser().getCode())
            .build();

        return ResponseEntity.ok(
            CommonApiResponse.<CommonCreateResponse>builder()
                .success(true)
                .message("카테고리 생성 성공")
                .data(responseDto)
                .build()
        );
    }

    @Operation(summary = "내가 만든 카테고리 목록 조회 API", description = "내가 만든 카테고리 목록을 조회합니다.")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "내가 만든 카테고리 목록 조회 성공",
            content = @Content(
                schema = @Schema(
                    implementation = CategoryResponseDto.class
                )
            )
        )
    })
    @GetMapping("")
    public ResponseEntity<CommonApiResponse<List<CategoryResponseDto>>> findByUserCode(
        @Parameter(hidden = true) @AuthenticationPrincipal User user,
        @RequestParam(defaultValue = "false") Boolean includeAllOption
    ) {
        List<CategoryResponseDto> responseDto = categoryService.findByUserCode(user.getCode(), includeAllOption);

        return ResponseEntity.ok(
            CommonApiResponse.<List<CategoryResponseDto>>builder()
                .success(true)
                .message("내가 만든 카테고리 목록 조회 성공")
                .data(responseDto)
                .build()
        );
    }
}
