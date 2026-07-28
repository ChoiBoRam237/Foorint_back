package com.example.foorint_back.User.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class UserLocationResponseDto {

    @Schema(name = "code", example = "2")
    private Long code;

    @Schema(name = "prevCode", example = "1")
    private Long prevCode;

    @Schema(name = "nextCode", example = "3")
    private Long nextCode;

    @Schema(name = "location", example = "경기도 가평시")
    private String location;

    @Schema(name = "visitCount", example = "10")
    private Integer visitCount;
}
