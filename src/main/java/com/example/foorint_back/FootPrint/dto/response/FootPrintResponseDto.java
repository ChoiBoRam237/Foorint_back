package com.example.foorint_back.FootPrint.dto.response;

import com.example.foorint_back.Category.dto.response.CategoryResponseDto;
import com.example.foorint_back.Common.response.CommonImgResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class FootPrintResponseDto {

    @Schema(name = "code", example = "1")
    private Long code;

    @Schema(name = "title", example = "제목입니다.")
    private String title;

    @Schema(name = "category")
    private CategoryResponseDto category;

    @Schema(name = "description", example = "오늘은 일본 오키나와에 가는 날이다.")
    private String description;

    @Schema(name = "imgUrl")
    private CommonImgResponse imgUrl; // 업로드된 이미지들 중 첫번째 이미지 url
}
