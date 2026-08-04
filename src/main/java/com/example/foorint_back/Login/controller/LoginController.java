package com.example.foorint_back.Login.controller;

import com.example.foorint_back.Common.response.CommonApiResponse;
import com.example.foorint_back.CustomerService.entity.CustomerRoom;
import com.example.foorint_back.CustomerService.repository.CustomerRoomRepository;
import com.example.foorint_back.Jwt.service.JwtService;
import com.example.foorint_back.Login.dto.request.GoogleRequestDto;
import com.example.foorint_back.Login.dto.request.KakaoRequestDto;
import com.example.foorint_back.Login.dto.response.GoogleUserInfoResponseDto;
import com.example.foorint_back.Login.dto.response.KakaoUserInfoResponseDto;
import com.example.foorint_back.Login.service.GoogleService;
import com.example.foorint_back.Login.service.KakaoService;
import com.example.foorint_back.User.dto.request.UserRequestDto;
import com.example.foorint_back.User.dto.response.UserResponseDto;
import com.example.foorint_back.User.entity.User;
import com.example.foorint_back.User.enums.LoginType;
import com.example.foorint_back.User.enums.UserRole;
import com.example.foorint_back.User.repository.UserRepository;
import com.example.foorint_back.User.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v3/api/login")
@Tag(name = "Login", description = "로그인 관련 API")
public class LoginController {
    private final UserRepository userRepository;
    private final CustomerRoomRepository customerRoomRepository;
    private final KakaoService kakaoService;
    private final GoogleService googleService;
    private final UserService userService;
    private final JwtService jwtService;

    @Operation(summary = "카카오 로그인 API", description = "카카오 로그인 후 code로 사용자 정보를 가져옵니다.")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "카카오 로그인 성공",
            content = @Content(
                schema = @Schema(
                    implementation = UserResponseDto.class
                )
            )
        )
    })
    @PostMapping("/kakao")
    public ResponseEntity<CommonApiResponse<UserResponseDto>> kakaoLogin(@RequestBody KakaoRequestDto dto) {
        KakaoUserInfoResponseDto kakaoUserInfo = kakaoService.getUserInfo(dto.getAccessToken());
        User user;
        Optional<User> optionalUser = userRepository.findBySocialId(String.valueOf(kakaoUserInfo.getId()));

        // 유저 정보가 DB에 저장되어 있으면 새로 저장하지 않고 바로 유저 정보 전달
        if (optionalUser.isPresent()) {
            user = optionalUser.get();
            // FCM 토큰, 알림 수신 여부 업데이트
            user.setFcmToken(dto.getFcmToken());
            user.setNotificationEnabled(dto.getNotificationEnabled());
            userRepository.save(user);
        } else {
            UserRequestDto requestDto = UserRequestDto.builder()
                .socialId(String.valueOf(kakaoUserInfo.getId()))
                .name(kakaoUserInfo.getKakaoAccount().getProfile().getNickName())
                .email(kakaoUserInfo.getKakaoAccount().getEmail())
                .profileImgUrl(kakaoUserInfo.getKakaoAccount().getProfile().getProfileImageUrl())
                .loginType(LoginType.KAKAO)
                .userRole(UserRole.USER)
                .fcmToken(dto.getFcmToken())
                .notificationEnabled(dto.getNotificationEnabled())
                .build();
            user = userService.loginOrRegister(requestDto);
        }

        Map<String, Object> token = jwtService.createToken(user.getCode(), user.getEmail());
        Long customerRoomCode = customerRoomRepository.findByUser_Code(user.getCode())
            .map(CustomerRoom::getCode)
            .orElse(null);

        UserResponseDto responseDto =
            UserResponseDto.builder()
                .accessToken(token.get("accessToken").toString())
                .refreshToken(token.get("refreshToken").toString())
                .code(user.getCode())
                .name(user.getName())
                .email(user.getEmail())
                .profileImgUrl(user.getProfileImgUrl())
                .loginType(user.getLoginType())
                .userRole(user.getUserRole())
                .customerRoomCode(customerRoomCode)
                .fcmToken(user.getFcmToken())
                .notificationEnabled(dto.getNotificationEnabled())
                .build();

        return ResponseEntity.ok(
            CommonApiResponse.<UserResponseDto>builder()
                .success(true)
                .message("카카오 로그인 성공")
                .data(responseDto)
                .build()
        );
    }

    @Operation(summary = "구글 로그인 API", description = "구글 로그인 후 idToken으로 사용자 정보를 가져옵니다.")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "구글 로그인 성공",
            content = @Content(
                schema = @Schema(
                    implementation = UserResponseDto.class
                )
            )
        )
    })
    @PostMapping("/google")
    public ResponseEntity<CommonApiResponse<UserResponseDto>> googleLogin(@RequestBody GoogleRequestDto dto) throws Exception {
        GoogleUserInfoResponseDto googleUserInfo = googleService.getUserInfo(dto.getIdToken());
        User user;
        Optional<User> optionalUser = userRepository.findBySocialId(googleUserInfo.getGoogleId());

        // 유저 정보가 DB에 저장되어 있으면 새로 저장하지 않고 바로 유저 정보 전달
        if (optionalUser.isPresent()) {
            user = optionalUser.get();
            // FCM 토큰, 알림 수신 여부 업데이트
            user.setFcmToken(dto.getFcmToken());
            user.setNotificationEnabled(dto.getNotificationEnabled());
            userRepository.save(user);
        } else {
            UserRequestDto requestDto = UserRequestDto.builder()
                .socialId(googleUserInfo.getGoogleId())
                .name(googleUserInfo.getName())
                .email(googleUserInfo.getEmail())
                .profileImgUrl(googleUserInfo.getPicture())
                .loginType(LoginType.GOOGLE)
                .userRole(UserRole.USER)
                .fcmToken(dto.getFcmToken())
                .notificationEnabled(dto.getNotificationEnabled())
                .build();
            user = userService.loginOrRegister(requestDto);
        }

        Map<String, Object> token = jwtService.createToken(user.getCode(), user.getEmail());
        Long customerRoomCode = customerRoomRepository.findByUser_Code(user.getCode())
            .map(CustomerRoom::getCode)
            .orElse(null);

        UserResponseDto responseDto =
            UserResponseDto.builder()
                .accessToken(token.get("accessToken").toString())
                .refreshToken(token.get("refreshToken").toString())
                .code(user.getCode())
                .name(user.getName())
                .email(user.getEmail())
                .profileImgUrl(user.getProfileImgUrl())
                .loginType(user.getLoginType())
                .userRole(user.getUserRole())
                .customerRoomCode(customerRoomCode)
                .fcmToken(user.getFcmToken())
                .notificationEnabled(dto.getNotificationEnabled())
                .build();

        return ResponseEntity.ok(
            CommonApiResponse.<UserResponseDto>builder()
                .success(true)
                .message("구글 로그인 성공")
                .data(responseDto)
                .build()
        );
    }
}
