package com.example.foorint_back.FootPrint.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class YearResponseDto {

    @Schema(name = "code", example = "1")
    private Integer code;

    @Schema(name = "name", example = "전체")
    private String name;
}
