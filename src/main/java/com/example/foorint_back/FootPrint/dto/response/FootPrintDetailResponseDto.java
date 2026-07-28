package com.example.foorint_back.FootPrint.dto.response;

import com.example.foorint_back.Category.dto.response.CategoryResponseDto;
import com.example.foorint_back.Common.response.CommonImgResponse;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FootPrintDetailResponseDto {

    @Schema(name = "code", example = "2")
    private Long code;

    @Schema(name = "prevCode", example = "1")
    private Long prevCode;

    @Schema(name = "nextCode", example = "3")
    private Long nextCode;

    @Schema(name = "title", example = "제목입니다.")
    private String title;

    @Schema(name = "location", example = "일본 오키나와")
    private String location;

    @Schema(name = "startDate", example = "2026.07.01")
    private LocalDateTime startDate;

    @Schema(name = "endDate", example = "2026.07.06")
    private LocalDateTime endDate;

    @Schema(name = "category")
    private CategoryResponseDto category;

    @Schema(name = "description", example = "오늘은 일본 오키나와에 가는 날이다.")
    private String description;

    @Schema(name = "imgList", example = "['aaa.png', 'bbb.png']")
    private List<CommonImgResponse> imgList;
}
