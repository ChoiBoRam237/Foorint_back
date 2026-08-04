package com.example.foorint_back.CustomerService.service;

import com.example.foorint_back.Common.exception.CustomException;
import com.example.foorint_back.Common.exception.ErrorCode;
import com.example.foorint_back.CustomerService.dto.request.CustomerMessageRequestDto;
import com.example.foorint_back.CustomerService.dto.response.CustomerMessageResponseDto;
import com.example.foorint_back.CustomerService.entity.CustomerMessage;
import com.example.foorint_back.CustomerService.entity.CustomerRoom;
import com.example.foorint_back.CustomerService.repository.CustomerMessageRepository;
import com.example.foorint_back.CustomerService.repository.CustomerRoomRepository;
import com.example.foorint_back.FcmToken.service.FcmTokenService;
import com.example.foorint_back.User.dto.response.UserResponseDto;
import com.example.foorint_back.User.entity.User;
import com.example.foorint_back.User.enums.UserRole;
import com.example.foorint_back.User.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerMessageService {
    private final SimpMessagingTemplate simpMessagingTemplate;
    private final CustomerRoomSessionManager customerRoomSessionManager;

    private final UserRepository userRepository;
    private final CustomerRoomRepository customerRoomRepository;
    private final CustomerMessageRepository customerMessageRepository;
    private final FcmTokenService fcmTokenService;

    @Transactional // 메시지 전송 Service
    public void sendMessage(Long customerRoomCode, CustomerMessageRequestDto dto) {
        User user = userRepository.findById(dto.getUserCode())
            .orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));
        CustomerRoom customerRoom = customerRoomRepository.findById(customerRoomCode)
            .orElseThrow(() -> new CustomException(ErrorCode.CUSTOMER_ROOM_NOT_FOUND));

        // 채팅 메시지 저장
        CustomerMessage customerMessage = CustomerMessage.builder()
            .user(user)
            .customerRoom(customerRoom)
            .message(dto.getMessage())
            .build();
        customerMessageRepository.save(customerMessage);

        // 마지막으로 읽은 메시지 업데이트 (관리자일 경우에만 실행)
        if (user.getUserRole() == UserRole.ADMIN) {
            updateLastReadMessage(customerRoomCode, customerMessage.getCode());
        }

        // 메시지 전송
        CustomerMessageResponseDto responseDto = CustomerMessageResponseDto.builder()
            .code(customerMessage.getCode())
            .user(
                UserResponseDto.builder()
                    .code(customerMessage.getUser().getCode())
                    .name(customerMessage.getUser().getName())
                    .profileImgUrl(customerMessage.getUser().getProfileImgUrl())
                    .build()
            )
            .message(customerMessage.getMessage())
            .createdAt(customerMessage.getCreatedAt())
            .build();
        simpMessagingTemplate.convertAndSend("/sub/room/" + customerRoomCode, responseDto);

        // FCM 푸시 알림 처리
        User receiver;

        if (user.getUserRole() == UserRole.ADMIN) {
            // 관리자가 보낸 경우 -> 고객
            receiver = customerRoom.getUser();
        } else {
            // 고객이 보낸 경우 -> 관리자
            receiver = userRepository.findByUserRole(UserRole.ADMIN)
                .orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));
        }

        boolean receiverInRoom = customerRoomSessionManager.isInRoom(customerRoomCode, receiver.getCode());
        String fcmToken = fcmTokenService.getFcmToken(receiver.getCode());

        if (!receiverInRoom && fcmToken != null) {
            fcmTokenService.send(
                fcmToken,
                user.getUserRole() == UserRole.ADMIN ? "푸린트 관리자" : user.getName(),
                "새로운 메시지가 왔습니다!"
            );
        }
    }

    @Transactional // 웰컴 메시지 전송 Service
    public void createWelcomeMessages(CustomerRoom customerRoom) {
        User admin = userRepository.findByUserRole(UserRole.ADMIN)
            .orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));

        // 첫 번째 안내 메시지
        CustomerMessage welcomeMessage = CustomerMessage.builder()
            .user(admin)
            .customerRoom(customerRoom)
            .message("안녕하세요. 푸린트입니다.")
            .build();

        // 두 번째 안내 메시지
        CustomerMessage guideMessage = CustomerMessage.builder()
            .user(admin)
            .customerRoom(customerRoom)
            .message("문의 내용을 남겨주시면 순차적으로 답변드리겠습니다.")
            .build();

        customerMessageRepository.saveAll(List.of(welcomeMessage, guideMessage));
    }

    @Transactional // 이전 채팅 내용 조회 Service
    public List<CustomerMessageResponseDto> findByCustomerRoomCode(Long userCode, Long customerRoomCode) {
        User user = userRepository.findById(userCode)
            .orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));
        List<CustomerMessage> customerMessageList = customerMessageRepository.findByCustomerRoom_Code(customerRoomCode);

        // 마지막으로 읽은 메시지 업데이트 (관리자일 경우에만 실행)
        if (!customerMessageList.isEmpty() && user.getUserRole() == UserRole.ADMIN) {
            Long lastMessageCode = customerMessageList.get(customerMessageList.size() - 1).getCode();
            updateLastReadMessage(customerRoomCode, lastMessageCode);
        }

        List<CustomerMessageResponseDto> responseDto = customerMessageList.stream()
            .map(item -> CustomerMessageResponseDto.builder()
                .code(item.getCode())
                .user(
                    UserResponseDto.builder()
                        .code(item.getUser().getCode())
                        .name(item.getUser().getName())
                        .profileImgUrl(item.getUser().getProfileImgUrl())
                        .build()
                )
                .message(item.getMessage())
                .createdAt(item.getCreatedAt())
                .build())
            .toList();

        return responseDto;
    }

    @Transactional // 마지막 메시지 조회 Service
    public CustomerMessageResponseDto findLastMessage(Long customerRoomCode) {
        return customerMessageRepository
                .findFirstByCustomerRoom_CodeOrderByCreatedAtDesc(customerRoomCode)
                .map(item -> CustomerMessageResponseDto.builder()
                    .code(item.getCode())
                    .message(item.getMessage())
                    .createdAt(item.getCreatedAt())
                    .build()
                )
                .orElse(
                    CustomerMessageResponseDto.builder()
                        .message("")
                        .createdAt(null)
                        .build()
                );
    }

    @Transactional // 안읽은 메시지 개수 조회 Service
    public Long unreadMessageCount(Long customerRoomCode) {
        List<CustomerMessage> customerMessageList = customerMessageRepository.findByCustomerRoom_Code(customerRoomCode);
        CustomerRoom customerRoom = customerRoomRepository.findById(customerRoomCode)
            .orElseThrow(() -> new CustomException(ErrorCode.CUSTOMER_ROOM_NOT_FOUND));

        // 한번도 읽은 적이 없는 경우
        if (customerRoom.getLastReadMessage() == null) {
            return (long) customerMessageList.size() - 2;
        }

        Long lastReadMessageCode = customerRoom.getLastReadMessage().getCode();

        return customerMessageRepository
                .countByCustomerRoom_CodeAndCodeGreaterThan(
                    customerRoomCode,
                    lastReadMessageCode
                );
    }

    @Transactional // 마지막으로 읽은 메시지 업데이트 Service
    public void updateLastReadMessage(Long customerRoomCode, Long lastMessageCode) {
        CustomerRoom customerRoom = customerRoomRepository.findById(customerRoomCode)
            .orElseThrow(() -> new CustomException(ErrorCode.CUSTOMER_ROOM_NOT_FOUND));
        CustomerMessage customerMessage = customerMessageRepository.findById(lastMessageCode)
            .orElseThrow(() -> new CustomException(ErrorCode.MESSAGE_NOT_FOUND));

        customerRoom.setLastReadMessage(customerMessage);
    }

    @Transactional // 모든 채팅 내용 삭제 Service
    public void deleteByCustomerRoomCode(Long customerRoomCode) {
        customerMessageRepository.deleteByCustomerRoom_Code(customerRoomCode);
    }
}
