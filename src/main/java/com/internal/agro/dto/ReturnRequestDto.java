package com.internal.agro.dto;

import com.internal.agro.entity.order.ReturnReason;
import com.internal.agro.entity.order.ReturnStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReturnRequestDto {
    private Long id;
    private OrderShortDto order;
    private CustomerProfileDto customerProfile;
    private ReturnReason reasonType;
    private String description;
    private ReturnStatus status;
    private String adminId;
    private List<String> mediaUrls;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
