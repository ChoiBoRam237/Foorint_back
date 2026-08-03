package com.example.foorint_back.WebSocket;

import com.example.foorint_back.CustomerService.service.CustomerRoomSessionManager;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import org.springframework.web.socket.messaging.SessionSubscribeEvent;

import java.util.Objects;

@Component
@RequiredArgsConstructor
public class WebSocketEventListener {
    private final CustomerRoomSessionManager chatRoomSessionManager;

    @EventListener // 채팅방 입장
    public void handleSubscribe(SessionSubscribeEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        String destination = accessor.getDestination();

        if (destination == null || !destination.startsWith("/sub/room/")) {
            return;
        }

        Long roomCode = Long.parseLong(destination.replace("/sub/room/", ""));
        Long userCode = (Long) accessor.getSessionAttributes().get("userCode");

        if(userCode == null) {
            return;
        }

        chatRoomSessionManager.enterRoom(
            accessor.getSessionId(),
            roomCode,
            userCode
        );
    }

    @EventListener // 연결 종료
    public void handleDisconnect(SessionDisconnectEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        chatRoomSessionManager.leaveRoom(accessor.getSessionId());
    }
}
