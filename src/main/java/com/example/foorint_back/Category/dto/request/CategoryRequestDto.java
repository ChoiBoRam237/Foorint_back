package com.example.foorint_back.Category.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class CategoryRequestDto {

    @NotNull(message = "카테고리 이름은 필수입니다.")
    @Schema(description = "카테고리 이름", example = "여행")
    String name;

    @NotNull(message = "카테고리 색상은 필수입니다.")
    @Schema(description = "카테고리 색상", example = "#FF0000")
    String color;
}
