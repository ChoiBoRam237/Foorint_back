package com.example.foorint_back.CustomerService.service;

import com.example.foorint_back.Common.exception.CustomException;
import com.example.foorint_back.Common.exception.ErrorCode;
import com.example.foorint_back.CustomerService.dto.response.CustomerListResponseDto;
import com.example.foorint_back.CustomerService.dto.response.CustomerMessageResponseDto;
import com.example.foorint_back.CustomerService.entity.CustomerRoom;
import com.example.foorint_back.CustomerService.repository.CustomerRoomRepository;
import com.example.foorint_back.User.dto.response.UserResponseDto;
import com.example.foorint_back.User.entity.User;
import com.example.foorint_back.User.enums.UserRole;
import com.example.foorint_back.User.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerRoomService {
    private final UserRepository userRepository;
    private final CustomerRoomRepository customerRoomRepository;
    private final CustomerMessageService customerMessageService;

    @Transactional // 고객센터 채팅방 생성 Service
    public CustomerRoom generateRoom(Long userCode) {
        User user = userRepository.findById(userCode)
            .orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));
        Boolean existsCustomerRoom = customerRoomRepository.existsByUser_Code(userCode);

        // 이미 만들어진 채팅방이 있을 경우
        if (existsCustomerRoom) {
            return customerRoomRepository.findByUser_Code(userCode)
                .orElseThrow(() -> new CustomException(ErrorCode.CUSTOMER_ROOM_NOT_FOUND));
        }

        // 고객센터 채팅방 생성
        CustomerRoom customerRoom = CustomerRoom.builder()
            .user(user)
            .build();
        CustomerRoom savedRoom = customerRoomRepository.save(customerRoom);

        // 첫 안내 메시지 전송
        customerMessageService.createWelcomeMessages(savedRoom);

        return savedRoom;
    }

    @Transactional // 고객센터 채팅방 목록 조회 Service
    public List<CustomerListResponseDto> findByAll(Long userCode) {
        User user = userRepository.findById(userCode)
            .orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));

        // 관리자가 아닐 경우 조회 불가능
        if (user.getUserRole() != UserRole.ADMIN) {
            return Collections.emptyList();
        }

        List<CustomerRoom> customerRoomList = customerRoomRepository.findAll();

        List<CustomerListResponseDto> responseDto = customerRoomList.stream()
            .map(item -> CustomerListResponseDto.builder()
                .code(item.getCode())
                .user(
                    UserResponseDto.builder()
                        .code(item.getUser().getCode())
                        .name(item.getUser().getName())
                        .profileImgUrl(item.getUser().getProfileImgUrl())
                        .build()
                )
                .lastMessage(customerMessageService.findLastMessage(item.getCode()).getMessage())
                .lastMessageCreatedAt(customerMessageService.findLastMessage(item.getCode()).getCreatedAt())
                .unreadMessageCount(customerMessageService.unreadMessageCount(item.getCode()))
                .build())
            .toList();

        return responseDto;
    }

    @Transactional // 채팅방 삭제 Service
    public void deleteByUserCode(Long userCode) {
        CustomerRoom customerRoom = customerRoomRepository.findByUser_Code(userCode)
            .orElseThrow(() -> new CustomException(ErrorCode.CUSTOMER_ROOM_NOT_FOUND));
        customerMessageService.deleteByCustomerRoomCode(customerRoom.getCode()); // 모든 채팅 내용 삭제
        customerRoomRepository.deleteById(customerRoom.getCode()); // 채팅방 삭제
    }
}
