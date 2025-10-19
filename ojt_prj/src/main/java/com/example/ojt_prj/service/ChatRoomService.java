package com.example.ojt_prj.service;

import com.example.ojt_prj.domain.entity.ChatRoom;
import com.example.ojt_prj.domain.repository.ChatRoomRepository;
import com.example.ojt_prj.presantation.dto.CreateChatRoomRequest;
import com.example.ojt_prj.presantation.dto.ChatRoomResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ChatRoomService {

    private final ChatRoomRepository chatRoomRepository;

    @Transactional
    public ChatRoomResponse createChatRoom(CreateChatRoomRequest request) {
        ChatRoom chatRoom = ChatRoom.builder()
                .vipId(request.getVipId())
                .coachId(request.getCoachId())
                .build();

        // ✅ SỬA: Chuyển UUID thành String trước khi gán
        chatRoom.setId(UUID.randomUUID().toString());

        chatRoom.setNew(true);

        ChatRoom savedChatRoom = chatRoomRepository.save(chatRoom);

        return toChatRoomResponse(savedChatRoom);
    }

    public List<ChatRoomResponse> findMyChatRooms(String userId) {
        List<ChatRoom> chatRooms = chatRoomRepository.findByVipIdOrCoachId(userId, userId);
        return chatRooms.stream()
                .map(this::toChatRoomResponse)
                .collect(Collectors.toList());
    }

    // Phương thức này bây giờ sẽ hoạt động đúng vì cả hai `id` đều là String
    private ChatRoomResponse toChatRoomResponse(ChatRoom chatRoom) {
        return ChatRoomResponse.builder()
                .id(chatRoom.getId())
                .vipId(chatRoom.getVipId())
                .coachId(chatRoom.getCoachId())
                .createdAt(chatRoom.getCreatedAt())
                .build();
    }
}