package com.example.ojt_prj.config;

import com.example.ojt_prj.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Slf4j
@Component
@RequiredArgsConstructor
public class StompChannelInterceptor implements ChannelInterceptor {

    private final JwtTokenProvider tokenProvider;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        if (accessor != null && StompCommand.CONNECT.equals(accessor.getCommand())) {
            log.info("--- STOMP Interceptor: Received CONNECT frame ---");

            String token = accessor.getFirstNativeHeader("passcode");
            if (!StringUtils.hasText(token)) {
                log.info("No passcode found, checking for Authorization header...");
                token = accessor.getFirstNativeHeader("Authorization");
                if (StringUtils.hasText(token) && token.startsWith("Bearer ")) {
                    token = token.substring(7);
                }
            }

            if (StringUtils.hasText(token)) {
                // ✅ BỌC TOÀN BỘ LOGIC TRONG TRY-CATCH
                try {
                    // Không cần gọi validateToken() riêng lẻ nếu getAuthentication() đã làm điều đó
                    Authentication authentication = tokenProvider.getAuthentication(token);
                    accessor.setUser(authentication);
                    log.info("--> SUCCESS: User '{}' authenticated for WebSocket session.", authentication.getName());
                } catch (Exception e) {
                    // Nếu có bất kỳ lỗi nào, ghi lại và từ chối kết nối
                    log.error("!!! WebSocket Authentication ERROR: Token validation failed.", e);
                    // Bằng cách trả về null, bạn đang âm thầm từ chối kết nối.
                    // Hoặc bạn có thể ném một exception để server gửi lại frame ERROR.
                    return null;
                }
            } else {
                log.warn("--> WARN: CONNECT frame received without a token.");
            }
        }
        return message;
    }
}