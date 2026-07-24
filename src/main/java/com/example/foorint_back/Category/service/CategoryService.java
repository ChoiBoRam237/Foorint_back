package com.example.foorint_back.Category.service;

import com.example.foorint_back.Category.dto.request.CategoryRequestDto;
import com.example.foorint_back.Category.dto.response.CategoryResponseDto;
import com.example.foorint_back.Category.entity.Category;
import com.example.foorint_back.Category.repository.CategoryRepository;
import com.example.foorint_back.Common.exception.CustomException;
import com.example.foorint_back.Common.exception.ErrorCode;
import com.example.foorint_back.User.entity.User;
import com.example.foorint_back.User.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

    @Transactional // 카테고리 생성 Service
    public Category generateCategory(Long userCode, CategoryRequestDto dto) {
        User user = userRepository.findById(userCode)
            .orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));

        // 카테고리 저장
        Category category = Category.builder()
            .user(user)
            .name(dto.getName())
            .color(dto.getColor())
            .build();

        return categoryRepository.save(category);
    }

    @Transactional // 유저 code에 맞는 카테고리 조회 Service
    public List<CategoryResponseDto> findByUserCode(Long userCode, Boolean includeAllOption) {
        List<Category> categories = categoryRepository.findByUser_CodeOrUserIsNull(userCode);

        List<CategoryResponseDto> responseDto = new ArrayList<>();

        if (includeAllOption) {
            responseDto.add(
                CategoryResponseDto.builder()
                    .code(-1)
                    .name("전체")
                    .color(null)
                    .build()
            );
        }

        responseDto.addAll(
            categories.stream()
                .map(item -> CategoryResponseDto.builder()
                    .code(Math.toIntExact(item.getCode()))
                    .name(item.getName())
                    .color(item.getColor())
                    .build())
                .toList()
        );

        return responseDto;
    }
}
