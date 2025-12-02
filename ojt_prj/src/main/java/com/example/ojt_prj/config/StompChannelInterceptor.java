package com.example.ojt_prj.config;

import com.example.ojt_prj.security.UserPrincipal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Collections;

@Slf4j
@Component
public class StompChannelInterceptor implements ChannelInterceptor {


    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        // Only process CONNECT frames for authentication
        if (accessor != null && StompCommand.CONNECT.equals(accessor.getCommand())) {
            log.info("--- STOMP Interceptor: Received CONNECT frame ---");

            // Read userId directly from X-User-ID header
            String userId = accessor.getFirstNativeHeader("X-User-Id");

            if (StringUtils.hasText(userId)) {
                try {
                    // Create UserPrincipal directly with userId (no JWT validation needed)
                    UserPrincipal principal = new UserPrincipal(userId, Collections.emptyList());
                    accessor.setUser(principal);
                    log.info("--> SUCCESS: User '{}' connected to WebSocket session.", userId);
                } catch (Exception e) {
                    log.error("!!! WebSocket Authentication ERROR: Failed to create UserPrincipal for userId: {}", userId, e);
                    return null; // Reject connection
                }
            } else {
                log.warn("--> WARN: CONNECT frame received without X-User-Id header.");
                return null; // Reject connection if no userId header
            }
        }
        return message;
    }
}