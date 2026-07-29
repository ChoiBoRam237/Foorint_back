package com.example.foorint_back.FootPrint.service;

import com.example.foorint_back.Category.dto.response.CategoryResponseDto;
import com.example.foorint_back.Common.exception.CustomException;
import com.example.foorint_back.Common.exception.ErrorCode;
import com.example.foorint_back.Common.response.CommonResponse;
import com.example.foorint_back.Common.response.CommonImgResponse;
import com.example.foorint_back.FootPrint.dto.request.FootPrintRequestDto;
import com.example.foorint_back.FootPrint.dto.response.*;
import com.example.foorint_back.Category.entity.Category;
import com.example.foorint_back.FootPrint.entity.FootPrint;
import com.example.foorint_back.FootPrint.entity.FootPrintImg;
import com.example.foorint_back.Category.repository.CategoryRepository;
import com.example.foorint_back.FootPrint.repository.FootPrintImgRepository;
import com.example.foorint_back.FootPrint.repository.FootPrintRepository;
import com.example.foorint_back.User.entity.User;
import com.example.foorint_back.User.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FootPrintService {
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final FootPrintRepository footPrintRepository;
    private final FootPrintImgRepository footPrintImgRepository;
    private final FootPrintImgService footPrintImgService;

    @Transactional // 발자국 생성 Service
    public FootPrint generateFoorint(Long userCode, FootPrintRequestDto dto) {
        User user = userRepository.findById(userCode)
            .orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));

        Category category = categoryRepository.findById((dto.getCategoryCode()))
            .orElseThrow(() -> new CustomException(ErrorCode.CATEGORY_NOT_FOUND));


        // 정보 저장
        FootPrint footPrint = FootPrint.builder()
            .user(user)
            .title(dto.getTitle())
            .location(dto.getLocation())
            .startDate(dto.getStartDate())
            .endDate(dto.getEndDate())
            .category(category)
            .description(dto.getDescription())
            .build();
        FootPrint savedFoorint = footPrintRepository.save(footPrint);

        // 이미지 있을 때만 이미지 저장
        if (dto.getImgList() != null && !dto.getImgList().isEmpty()) {
            // 이미지 저장
            List<String> imgUrl = footPrintImgService.savedFoorintImg(dto.getImgList());
            for (String img : imgUrl) {
                FootPrintImg footPrintImg = FootPrintImg.builder()
                    .user(user)
                    .footPrint(savedFoorint)
                    .folderName("/uploads/")
                    .imgUrl(img)
                    .build();
                footPrintImgRepository.save(footPrintImg);
            }
        }

        return savedFoorint;
    }

    @Transactional // 특정 발자국 상세 조회 Service
    public FootPrintDetailResponseDto findByFootPrintCode(Long userCode, Long footPrintCode) {
        FootPrint footPrint = footPrintRepository.findById(footPrintCode)
            .orElseThrow(() -> new CustomException(ErrorCode.FOOTPRINT_NOT_FOUND));
        List<CommonImgResponse> footPrintImgList = footPrintImgService.findByFootPrintCode(footPrintCode);

        List<FootPrint> footPrintList = footPrintRepository.findByUser_CodeAndLocationOrderByStartDate(
            userCode,
            footPrint.getLocation()
        );

        Long prevCode = null;
        Long nextCode = null;

        for (int i = 0; i < footPrintList.size(); i++) {
            if (footPrintList.get(i).getCode().equals(footPrintCode)) {
                prevCode = i > 0 ? footPrintList.get(i - 1).getCode() : null;
                nextCode = i < footPrintList.size() - 1 ? footPrintList.get(i + 1).getCode() : null;
                break;
            }
        }

        FootPrintDetailResponseDto responseDto =
            FootPrintDetailResponseDto.builder()
                .code(footPrint.getCode())
                .prevCode(prevCode)
                .nextCode(nextCode)
                .title(footPrint.getTitle())
                .location(footPrint.getLocation())
                .startDate(footPrint.getStartDate())
                .endDate(footPrint.getEndDate())
                .category(
                    CategoryResponseDto.builder()
                        .code(Math.toIntExact(footPrint.getCategory().getCode()))
                        .name(footPrint.getCategory().getName())
                        .color(footPrint.getCategory().getColor())
                        .build()
                )
                .description(footPrint.getDescription())
                .imgList(footPrintImgList)
                .build();

        return responseDto;
    }

    @Transactional // 내가 만든 발자국 목록 조회 Service
    public List<FootPrintResponseDto> findByUserCode(Long userCode, Integer year, Integer categoryCode, String keyword) {
        List<FootPrint> footPrintList = footPrintRepository.findByFilter(userCode, year, categoryCode, keyword);

        List<FootPrintResponseDto> responseDto = footPrintList.stream()
            .map(item -> FootPrintResponseDto.builder()
                .code(item.getCode())
                .title(item.getTitle())
                .category(
                    CategoryResponseDto.builder()
                        .code(Math.toIntExact(item.getCategory().getCode()))
                        .name(item.getCategory().getName())
                        .color(item.getCategory().getColor())
                        .build()
                )
                .description(item.getDescription())
                .imgUrl(footPrintImgService.firstImgFindByFootPrintCode(item.getCode()))
                .build())
            .toList();

        return responseDto;
    }

    @Transactional // 내가 발자국을 업로드한 년도 리스트 조회 Service
    public List<YearResponseDto> findYearListByUserCode(Long userCode) {
        List<Long> yearList = footPrintRepository.findYearListByUserCode(userCode);

        List<YearResponseDto> responseDto = new ArrayList<>();
        responseDto.add(
            YearResponseDto.builder()
                .code(-1)
                .name("전체")
                .build()
        );
        responseDto.addAll(
            yearList.stream()
                .map(year -> YearResponseDto.builder()
                    .code(Math.toIntExact(year))
                    .name(String.valueOf(year))
                    .build())
                .toList()
        );

        return responseDto;
    }

    @Transactional // 월별 발자국 목록 조회 Service
    public List<FootPrintMonthResponseDto> findByMonth(Long userCode, OffsetDateTime startDate) {
        List<FootPrint> footPrintList = footPrintRepository.findByYearAndMonth(userCode, startDate.getYear(), startDate.getMonthValue());

        List<FootPrintMonthResponseDto> responseDto = footPrintList.stream()
            .collect(Collectors.groupingBy(item -> item.getStartDate().toLocalDate()))
            .values()
            .stream()
            .map(list -> {
                FootPrint first = list.get(0);

                return FootPrintMonthResponseDto.builder()
                    .startDate(first.getStartDate())
                    .color(first.getCategory().getColor())
                    .count(list.size())
                    .build();
            })
            .toList();

        return responseDto;
    }

    @Transactional // 일별 발자국 목록 조회 Service
    public List<FootPrintDayResponseDto> findByDay(Long userCode, OffsetDateTime startDate) {
        List<FootPrint> footPrintList = footPrintRepository.findByYearAndMonthAndDate(
            userCode,
            startDate.getYear(),
            startDate.getMonthValue(),
            startDate.getDayOfMonth()
        );

        List<FootPrintDayResponseDto> responseDto = footPrintList.stream()
            .map(item -> FootPrintDayResponseDto.builder()
                .code(item.getCode())
                .title(item.getTitle())
                .startDate(item.getStartDate())
                .endDate(item.getEndDate())
                .category(item.getCategory())
                .build())
            .toList();

        return responseDto;
    }

    @Transactional // 발자국 수정 Service
    public CommonResponse updateByFootPrintCode(Long footPrintCode, FootPrintRequestDto dto, List<Long> removeImgCodeList) {
        FootPrint footPrint = footPrintRepository.findById(footPrintCode)
            .orElseThrow(() -> new CustomException(ErrorCode.FOOTPRINT_NOT_FOUND));
        Category category = categoryRepository.findById(dto.getCategoryCode())
            .orElseThrow(() -> new CustomException(ErrorCode.CATEGORY_NOT_FOUND));

        if (
            (dto.getImgList() != null && !dto.getImgList().isEmpty()) ||
            (removeImgCodeList != null && !removeImgCodeList.isEmpty())
        ) {
            footPrintImgService.updateByFootPrintCode(footPrintCode, dto.getImgList(), removeImgCodeList);
        }

        footPrint.update(dto, category);

        return CommonResponse.builder()
                .code(footPrint.getCode())
                .userCode(footPrint.getUser().getCode())
                .build();
    }

    @Transactional // 발자국 code에 맞는 발자국 삭제 Service
    public void deleteByFootPrintCode(Long footPrintCode) {
        footPrintImgService.deleteByFootPrintCode(footPrintCode); // 이미지 삭제
        footPrintRepository.deleteById(footPrintCode); // 발자국 삭제
    }

    @Transactional // 유저 code에 맞는 발자국 모두 삭제 Service
    public void deleteByUserCode(Long userCode) {
        List<FootPrint> footPrintList = footPrintRepository.findByUser_Code(userCode);
        footPrintList.forEach(
            footPrint -> deleteByFootPrintCode(footPrint.getCode())
        );
    }
}
