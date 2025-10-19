package com.example.ojt_prj.presantation.controller;

import com.example.ojt_prj.presantation.dto.ChatRoomResponse;
import com.example.ojt_prj.presantation.dto.CreateChatRoomRequest;
import com.example.ojt_prj.presantation.dto.MessageResponse;
import com.example.ojt_prj.security.UserPrincipal;
import com.example.ojt_prj.service.ChatRoomService;
import com.example.ojt_prj.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ChatRoomController {

    private final ChatRoomService chatRoomService;
    private final MessageService messageService;

    @PostMapping("/internal/api/v1/chat-rooms")
    public ResponseEntity<ChatRoomResponse> createChatRoom(@RequestBody CreateChatRoomRequest request) {
        ChatRoomResponse response = chatRoomService.createChatRoom(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/api/v1/chat-rooms/me")
    public ResponseEntity<List<ChatRoomResponse>> getMyChatRooms(@AuthenticationPrincipal UserPrincipal currentUser) {
        List<ChatRoomResponse> chatRooms = chatRoomService.findMyChatRooms(currentUser.getId());
        return ResponseEntity.ok(chatRooms);
    }

    @GetMapping("/api/v1/chat-rooms/{roomId}/messages")
    public ResponseEntity<Page<MessageResponse>> getMessageHistory(
            @PathVariable String roomId, // ✅ SỬA LỖI: Đổi UUID thành String
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PageableDefault(size = 50, sort = "timestamp,desc") Pageable pageable) {

        // TODO: Add validation to ensure the currentUser is part of the roomId

        Page<MessageResponse> messageHistory = messageService.getMessageHistory(roomId, pageable);
        return ResponseEntity.ok(messageHistory);
    }
}
