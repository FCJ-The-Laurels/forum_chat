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

        // Chỉ xử lý frame CONNECT để xác thực
        if (accessor != null && StompCommand.CONNECT.equals(accessor.getCommand())) {
            log.info("--- STOMP Interceptor: Received CONNECT frame ---");

            // --- SỬA ĐỔI BẮT ĐẦU ---
            // 1. Đọc token từ header "Authorization" theo chuẩn Bearer Token
            String authHeader = accessor.getFirstNativeHeader("Authorization");
            String jwt = null;

            if (StringUtils.hasText(authHeader) && authHeader.startsWith("Bearer ")) {
                jwt = authHeader.substring(7);
            }
            // --- SỬA ĐỔI KẾT THÚC ---

            if (StringUtils.hasText(jwt)) {
                try {
                    Authentication authentication = tokenProvider.getAuthentication(jwt);

                    // --- SỬA ĐỔI BẮT ĐẦU ---
                    // 2. Thêm kiểm tra null để tránh NullPointerException
                    if (authentication != null) {
                        accessor.setUser(authentication);
                        log.info("--> SUCCESS: User '{}' authenticated for WebSocket session.", authentication.getName());
                    } else {
                        // Trường hợp token hợp lệ về cú pháp nhưng không xác thực được (ví dụ: hết hạn, sai chữ ký)
                        log.error("!!! WebSocket Authentication FAILED: Authentication object is null.");
                        return null; // Từ chối kết nối
                    }
                    // --- SỬA ĐỔI KẾT THÚC ---

                } catch (Exception e) {
                    // Bắt các lỗi khác có thể xảy ra trong quá trình xác thực
                    log.error("!!! WebSocket Authentication ERROR: Token validation failed.", e);
                    return null; // Từ chối kết nối
                }
            } else {
                log.warn("--> WARN: CONNECT frame received without a valid token.");
                return null; // Từ chối kết nối nếu không có token
            }
        }
        return message;
    }
}