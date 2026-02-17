package com.internal.agro.dto;

import com.internal.agro.enums.TicketStatus;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class SupportTicketDto {
    private Long id;
    private String userId;
    private String userName;
    private String guestEmail;
    private String userType;
    private String subject;
    private String description;
    private TicketStatus status;
    private String assignedAdminName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
