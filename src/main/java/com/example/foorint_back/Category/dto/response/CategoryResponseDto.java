package com.example.foorint_back.Category.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CategoryResponseDto {

    @Schema(name = "code", example = "1")
    private Integer code;

    @Schema(name = "name", example = "여행")
    private String name;

    @Schema(name = "color", example = "#FF0000")
    private String color;
}
