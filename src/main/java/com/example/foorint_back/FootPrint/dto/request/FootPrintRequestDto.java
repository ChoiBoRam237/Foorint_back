package com.example.foorint_back.FootPrint.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class FootPrintRequestDto {

    @NotNull(message = "제목은 필수입니다.")
    @Schema(description = "제목", example = "제목입니다.")
    String title;

    @NotNull(message = "여행 장소는 필수입니다.")
    @Schema(description = "여행 장소", example = "일본 오키나와")
    String location;

    @NotNull(message = "여행 시작 날짜는 필수입니다.")
    @Schema(description = "여행 시작 날짜", example = "2026.07.01")
    LocalDateTime startDate;

    @NotNull(message = "여행 종료 날짜는 필수입니다.")
    @Schema(description = "여행 종료 날짜", example = "2026.07.06")
    LocalDateTime endDate;

    @Schema(description = "카테고리 코드", example = "1")
    Long categoryCode;

    @Schema(description = "내용", example = "오늘은 일본 오키나와에 가는 날이다.")
    String description;

    @Schema(description = "이미지 리스트 (최대 5장)")
    List<MultipartFile> imgList;
}
