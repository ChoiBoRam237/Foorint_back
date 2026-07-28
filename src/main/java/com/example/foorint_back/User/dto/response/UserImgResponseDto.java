package com.example.foorint_back.User.dto.response;

import com.example.foorint_back.Common.response.CommonImgResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class UserImgResponseDto {

    @Schema(name = "code", example = "2")
    private Long code;

    @Schema(name = "prevCode", example = "1")
    private Long prevCode;

    @Schema(name = "nextCode", example = "3")
    private Long nextCode;

    @Schema(name = "imgUrl")
    private CommonImgResponse imgUrl;
}
