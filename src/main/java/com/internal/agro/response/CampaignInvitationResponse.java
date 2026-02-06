package com.internal.agro.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CampaignInvitationResponse {
    private Long id;
    private CampaignResponse campaign;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime respondedAt;
}
