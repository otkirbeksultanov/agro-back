package com.internal.agro.response.order;

import com.internal.agro.dto.FarmerProfileDto;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderResponse {
    private Long id;
    private Double totalAmount;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<OrderItemResponse> items;
    private List<OrderHistoryResponse> history;
    private FarmerProfileDto farmer;
}
