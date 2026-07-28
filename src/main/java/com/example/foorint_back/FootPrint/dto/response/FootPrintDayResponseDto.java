package com.example.foorint_back.FootPrint.dto.response;

import com.example.foorint_back.Category.entity.Category;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Builder
@Getter
public class FootPrintDayResponseDto {

    @Schema(name = "code", example = "1")
    private Long code;

    @Schema(name = "title", example = "제목입니다.")
    private String title;

    @Schema(name = "startDate", example = "2026.07.01")
    private LocalDateTime startDate;

    @Schema(name = "endDate", example = "2026.07.01")
    private LocalDateTime endDate;

    @Schema(name = "category")
    private Category category;
}
