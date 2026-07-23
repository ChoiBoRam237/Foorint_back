package com.example.foorint_back.Category.entity;

import com.example.foorint_back.Common.entity.BaseTime;
import com.example.foorint_back.User.entity.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Category extends BaseTime {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long code;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_code")
    private User user; // null 이면 기본 카테고리

    @Column(nullable = false)
    private String name; // 카테고리 이름

    @Column(nullable = false)
    private String color; // 카테고리 색상
}
