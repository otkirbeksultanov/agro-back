package com.internal.agro.response.order;

import com.internal.agro.dto.FarmerProfileDto;
import com.internal.agro.entity.order.PaymentMethod;
import com.internal.agro.entity.order.PaymentStatus;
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

    private PaymentMethod paymentMethod;
    private PaymentStatus paymentStatus;

    private List<OrderItemResponse> items;
    private List<OrderHistoryResponse> history;
    private FarmerProfileDto farmer;
}
