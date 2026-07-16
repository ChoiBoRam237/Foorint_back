package com.example.foorint_back.User.service;

import com.example.foorint_back.Common.exception.CustomException;
import com.example.foorint_back.Common.exception.ErrorCode;
import com.example.foorint_back.Login.dto.response.KakaoUserInfoResponseDto;
import com.example.foorint_back.User.dto.request.UserRequestDto;
import com.example.foorint_back.User.entity.User;
import com.example.foorint_back.User.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;

    @Transactional // 회원가입
    public User loginOrRegister(UserRequestDto userInfo) {
        return userRepository
            .findBySocialId(userInfo.getSocialId())
            .orElseGet(() -> {
                User user = User.builder()
                    .socialId(userInfo.getSocialId())
                    .email(userInfo.getEmail())
                    .name(userInfo.getName())
                    .profileImgUrl(userInfo.getProfileImgUrl())
                    .loginType(userInfo.getLoginType())
                    .build();

                return userRepository.save(user);
            });
    }

    @Transactional // 특정 유저 조회 Service
    public User findByUserCode(Long userCode) {
        return userRepository.findById(userCode)
            .orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));
    }
}
