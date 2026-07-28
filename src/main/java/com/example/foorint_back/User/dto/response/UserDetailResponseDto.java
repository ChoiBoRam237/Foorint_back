package com.example.foorint_back.User.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserDetailResponseDto {

    @Schema(name = "code", example = "1")
    private Long code;

    @Schema(name = "name", example = "홍길동")
    private String name;

    @Schema(name = "email", example = "aaa@example.com")
    private String email;

    @Schema(name = "profileImgUrl", example = "aaa.png")
    private String profileImgUrl;

    @Schema(name = "footPrintCount", example = "20")
    private Integer footPrintCount; // 총 발자국 수

    @Schema(name = "locationCount", example = "10")
    private Long locationCount; // 여행장소 수

    @Schema(name = "imgCount", example = "30")
    private Integer imgCount; // 업로드한 이미지 개수
}
