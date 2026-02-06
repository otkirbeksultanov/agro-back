package com.internal.agro.dto;

import com.internal.agro.enums.SenderType;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class ChatMessageDto {
    private Long id;
    private Long ticketId;
    private String senderId;
    private String senderName;
    private SenderType senderType;
    private String content;
    private String imageUrl;
    private boolean read;
    private LocalDateTime createdAt;
}
