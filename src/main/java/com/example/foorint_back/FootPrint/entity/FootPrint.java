package com.example.foorint_back.FootPrint.entity;

import com.example.foorint_back.Category.entity.Category;
import com.example.foorint_back.Common.entity.BaseTime;
import com.example.foorint_back.FootPrint.dto.request.FootPrintRequestDto;
import com.example.foorint_back.User.entity.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FootPrint extends BaseTime {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long code;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_code")
    private User user;

    @Column(nullable = false)
    private String title; // 제목

    @Column(nullable = false)
    private String location; // 여행 장소

    @Column(nullable = false)
    private LocalDateTime startDate; // 여행 시작 날짜

    @Column(nullable = false)
    private LocalDateTime endDate; // 여행 종료 날짜

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_code")
    private Category category; // 카테고리

    @Column(columnDefinition = "TEXT")
    private String description; // 내용

    public void update(FootPrintRequestDto dto, Category category) {
        this.title = dto.getTitle();
        this.location = dto.getLocation();
        this.startDate = dto.getStartDate();
        this.endDate = dto.getEndDate();
        this.category = category;
        this.description = dto.getDescription();
    }
}
