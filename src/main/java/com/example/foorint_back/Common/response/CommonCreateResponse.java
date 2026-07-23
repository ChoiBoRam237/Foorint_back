package com.example.foorint_back.Common.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CommonCreateResponse {

    @Schema(name = "code", example = "1")
    private Long code;

    @Schema(name = "userCode", example = "1")
    private Long userCode;
}
