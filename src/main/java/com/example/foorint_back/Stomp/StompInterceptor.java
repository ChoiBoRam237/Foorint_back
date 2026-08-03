package com.example.foorint_back.Stomp;

import com.example.foorint_back.Jwt.JwtTokenProvider;
import com.example.foorint_back.User.entity.User;
import com.example.foorint_back.User.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.Collections;

@Component
@RequiredArgsConstructor
public class StompInterceptor implements ChannelInterceptor {
    private final JwtTokenProvider jwtTokenProvider;
    private final UserRepository userRepository;

    @Override
    public Message<?> preSend(
        Message<?> message,
        MessageChannel channel
    ) {

        StompHeaderAccessor accessor =
            MessageHeaderAccessor.getAccessor(
                message,
                StompHeaderAccessor.class
            );

        if(StompCommand.CONNECT.equals(accessor.getCommand())) {
            String authorization = accessor.getFirstNativeHeader("Authorization");

            if(authorization == null || !authorization.startsWith("Bearer ")) {
                throw new IllegalArgumentException("JWT missing");
            }

            String token = authorization.substring(7);

            if (!jwtTokenProvider.validateToken(token)) {
                throw new IllegalArgumentException("Invalid or expired token");
            }

            Long userCode = jwtTokenProvider.getUserCode(token);
            User user = userRepository.findById(userCode).orElse(null);

            UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(user, null, Collections.emptyList());

            accessor.getSessionAttributes().put("userCode", userCode);
            accessor.setUser(auth);
        }

        return message;
    }
}
