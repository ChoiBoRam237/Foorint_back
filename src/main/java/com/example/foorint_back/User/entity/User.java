package com.example.foorint_back.User.entity;

import com.example.foorint_back.Common.entity.BaseTime;
import com.example.foorint_back.User.enums.LoginType;
import com.example.foorint_back.User.enums.UserRole;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.*;
import lombok.*;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User extends BaseTime {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long code;

    @Column(nullable = false)
    private String socialId; // 구글 아이디 or 카카오 아이디

    @Column(nullable = false)
    private String email; // 이메일

    @Column
    private String name; // 사용자 이름

    @Column
    private String profileImgUrl; // 프로필 이미지 url

    @Column(nullable = false)
    private LoginType loginType; // google or kakao

    @Column(nullable = false)
    private UserRole userRole; // user or admin

    @Column(nullable = false)
    private String fcmToken; // FCM 토큰

    @Column(nullable = false)
    private Boolean notificationEnabled; // 알림 수신 여부
}
