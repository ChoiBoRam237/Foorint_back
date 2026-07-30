package com.example.foorint_back.CustomerService.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class CustomerMessageRequestDto {

    @NotNull(message = "유저 코드는 필수입니다.")
    @Schema(description = "유저 코드", example = "1")
    Long userCode;

    @NotNull(message = "메시지는 필수입니다.")
    @Schema(description = "메시지", example = "메시지입니다.")
    String message;
}
