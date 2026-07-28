package com.example.foorint_back.FootPrint.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class FootPrintMonthResponseDto {

    @Schema(name = "startDate", example = "2026-07-01")
    private LocalDateTime startDate;

    @Schema(name = "color", example = "#FF0000")
    private String color;

    @Schema(name = "count", example = "2")
    private Integer count;
}
