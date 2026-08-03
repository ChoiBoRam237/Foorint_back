package com.example.foorint_back.CustomerService.service;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class CustomerRoomSessionManager {
    // roomCode -> userCode 목록
    private final Map<Long, Set<Long>> roomSubscribers = new ConcurrentHashMap<>();

    // sessionId -> roomCode
    private final Map<String, Long> sessionRoomMap = new ConcurrentHashMap<>();

    // sessionId -> userCode
    private final Map<String, Long> sessionUserMap = new ConcurrentHashMap<>();

    public void enterRoom(String sessionId, Long roomCode, Long userCode) {
        roomSubscribers
            .computeIfAbsent(roomCode, k -> ConcurrentHashMap.newKeySet())
            .add(userCode);

        sessionRoomMap.put(sessionId, roomCode);
        sessionUserMap.put(sessionId, userCode);
    }

    public void leaveRoom(String sessionId) {
        Long roomCode = sessionRoomMap.remove(sessionId);
        Long userCode = sessionUserMap.remove(sessionId);

        if (roomCode == null || userCode == null) {
            return;
        }

        Set<Long> users = roomSubscribers.get(roomCode);

        if (users != null) {
            users.remove(userCode);

            if (users.isEmpty()) {
                roomSubscribers.remove(roomCode);
            }
        }
    }

    public boolean isInRoom(Long roomCode, Long userCode) {
        Set<Long> users = roomSubscribers.get(roomCode);
        return users != null && users.contains(userCode);
    }
}
