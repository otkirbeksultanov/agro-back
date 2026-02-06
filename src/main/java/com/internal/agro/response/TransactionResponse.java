package com.internal.agro.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TransactionResponse {
    private Long id;
    private Double amount;
    private Double commission;
    private String type;
    private Long orderId;
    private LocalDateTime createdAt;
    private String typeLabel;
}
