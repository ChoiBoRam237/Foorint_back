package com.example.foorint_back.User.service;

import com.example.foorint_back.Common.exception.CustomException;
import com.example.foorint_back.Common.exception.ErrorCode;
import com.example.foorint_back.Common.response.CommonImgResponse;
import com.example.foorint_back.CustomerService.service.CustomerRoomService;
import com.example.foorint_back.FootPrint.entity.FootPrint;
import com.example.foorint_back.FootPrint.entity.FootPrintImg;
import com.example.foorint_back.FootPrint.repository.FootPrintImgRepository;
import com.example.foorint_back.FootPrint.repository.FootPrintRepository;
import com.example.foorint_back.FootPrint.service.FootPrintService;
import com.example.foorint_back.User.dto.request.UserRequestDto;
import com.example.foorint_back.User.dto.response.UserDetailResponseDto;
import com.example.foorint_back.User.dto.response.UserImgResponseDto;
import com.example.foorint_back.User.dto.response.UserLocationResponseDto;
import com.example.foorint_back.User.entity.User;
import com.example.foorint_back.User.enums.UserRole;
import com.example.foorint_back.User.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final FootPrintRepository footPrintRepository;
    private final FootPrintImgRepository footPrintImgRepository;
    private final FootPrintService footPrintService;
    private final CustomerRoomService customerRoomService;

    @Transactional // 회원가입 Service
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
                    .userRole(UserRole.USER)
                    .fcmToken(userInfo.getFcmToken())
                    .notificationEnabled(userInfo.getNotificationEnabled())
                    .build();

                return userRepository.save(user);
            });
    }

    @Transactional // 특정 유저 정보 조회 Service
    public UserDetailResponseDto findByUserCode(Long userCode) {
        User user = userRepository.findById(userCode)
            .orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));

        // 내가 등록한 발자국 목록
        List<FootPrint> footPrintList = footPrintRepository.findByUser_Code(userCode);
        List<FootPrintImg> footPrintImgList = footPrintImgRepository.findByUser_Code(userCode);

        UserDetailResponseDto responseDto = UserDetailResponseDto.builder()
            .code(user.getCode())
            .name(user.getName())
            .email(user.getEmail())
            .profileImgUrl(user.getProfileImgUrl())
            .footPrintCount(footPrintList.size())
            .locationCount(
                footPrintList.stream()
                    .map(FootPrint::getLocation)
                    .distinct()
                    .count()
            )
            .imgCount(footPrintImgList.size())
            .build();

        return responseDto;
    }

    @Transactional // 여행장소 목록 조회 Service
    public List<UserLocationResponseDto> findLocationByUserCode(Long userCode, Integer year) {
        List<FootPrint> footPrintList = footPrintRepository.findByFilter(userCode, year, -1, "");

        // 여행 날짜순 정렬
        footPrintList.sort(Comparator.comparing(FootPrint::getStartDate));

        // 같은 장소 그룹핑
        Map<String, List<FootPrint>> grouped = footPrintList.stream()
            .collect(
                Collectors.groupingBy(
                    FootPrint::getLocation,
                    LinkedHashMap::new,
                    Collectors.toList()
                )
            );

        List<Map.Entry<String, List<FootPrint>>> entries = new ArrayList<>(grouped.entrySet());

        List<UserLocationResponseDto> responseDto = new ArrayList<>();

        for (Map.Entry<String, List<FootPrint>> entry : entries) {
            List<FootPrint> list = entry.getValue();
            FootPrint current = list.get(0);

            responseDto.add(
                UserLocationResponseDto.builder()
                    .code(current.getCode())
                    .location(current.getLocation())
                    .visitCount(list.size())
                    .build()
            );
        }

        return responseDto;
    }

    @Transactional // 업로드한 이미지 목록 조회 Service
    public List<UserImgResponseDto> findImgByUserCode(Long userCode, Integer year) {
        List<FootPrintImg> footPrintImgList = footPrintImgRepository.findByFilter(userCode, year);

        List<UserImgResponseDto> responseDto = IntStream.range(0, footPrintImgList.size())
            .mapToObj(i -> {
                FootPrintImg current = footPrintImgList.get(i);

                return UserImgResponseDto.builder()
                    .code(current.getFootPrint().getCode())
                    .prevCode(i > 0 ? footPrintImgList.get(i - 1).getFootPrint().getCode() : null)
                    .nextCode(i < footPrintImgList.size() - 1
                        ? footPrintImgList.get(i + 1).getFootPrint().getCode()
                        : null)
                    .imgUrl(
                        CommonImgResponse.builder()
                            .code(current.getCode())
                            .folderName(current.getFolderName())
                            .imgUrl(current.getImgUrl())
                            .build()
                    )
                    .build();
            })
            .toList();

        return responseDto;
    }

    @Transactional // 푸시 알림 수신 여부 업데이트 Service
    public void updateNotificationEnabled(Long userCode, Boolean notificationEnabled) {
        User user = userRepository.findById(userCode)
            .orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));
        user.setNotificationEnabled(notificationEnabled);
    }

    @Transactional // 계정 탈퇴 Service
    public void deleteByUserCode(Long userCode) {
        footPrintService.deleteByUserCode(userCode); // 내가 만든 모든 발자국 삭제
        customerRoomService.deleteByUserCode(userCode); // 채팅 내용 및 채팅방 삭제
        userRepository.deleteById(userCode);// 유저 정보 삭제
    }
}
