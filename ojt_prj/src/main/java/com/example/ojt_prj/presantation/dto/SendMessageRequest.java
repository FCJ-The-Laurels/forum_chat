package com.example.ojt_prj.presantation.dto;

import com.example.ojt_prj.domain.document.component.FileMetadata;
import com.example.ojt_prj.domain.enums.MessageType;
import lombok.Data;

@Data
public class SendMessageRequest {

    private MessageType type;

    // Used for TEXT messages
    private String content;

    // Used for IMAGE, VOICE, FILE messages
    private String fileUrl;

    // Used for IMAGE, VOICE, FILE messages
    private FileMetadata fileMetadata;
}
