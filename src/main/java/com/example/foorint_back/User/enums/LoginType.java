package com.example.foorint_back.User.enums;

public enum LoginType {
    KAKAO("카카오"),
    GOOGLE("구글");

    private final String description;

    LoginType(String description) {
        this.description = description;
    }
}
