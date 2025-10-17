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
    import java.util.UUID;

    @RestController
    @RequiredArgsConstructor
    public class ChatRoomController {

        private final ChatRoomService chatRoomService;
        private final MessageService messageService;

        /**
         * Internal API for other services to create a chat room.
         */
        @PostMapping("/internal/api/v1/chat-rooms")
        public ResponseEntity<ChatRoomResponse> createChatRoom(@RequestBody CreateChatRoomRequest request) {
            ChatRoomResponse response = chatRoomService.createChatRoom(request);
            return ResponseEntity.ok(response);
        }

        /**
         * Client-facing API for a user to get their chat rooms.
         */
        @GetMapping("/api/v1/chat-rooms/me")
        public ResponseEntity<List<ChatRoomResponse>> getMyChatRooms(@AuthenticationPrincipal UserPrincipal currentUser) {
            List<ChatRoomResponse> chatRooms = chatRoomService.findMyChatRooms(currentUser.getId());
            return ResponseEntity.ok(chatRooms);
        }

        /**
         * Client-facing API to get the message history for a specific chat room.
         */
        @GetMapping("/api/v1/chat-rooms/{roomId}/messages")
        public ResponseEntity<Page<MessageResponse>> getMessageHistory(
                @PathVariable UUID roomId,
                @AuthenticationPrincipal UserPrincipal currentUser,
                @PageableDefault(size = 50, sort = "timestamp,desc") Pageable pageable) {

            // TODO: Add validation to ensure the currentUser is part of the roomId
            // For example: chatRoomService.isUserInRoom(currentUser.getId(), roomId);

            Page<MessageResponse> messageHistory = messageService.getMessageHistory(roomId, pageable);
            return ResponseEntity.ok(messageHistory);
        }
    }
