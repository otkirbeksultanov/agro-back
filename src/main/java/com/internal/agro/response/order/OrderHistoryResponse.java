package com.internal.agro.response.order;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class OrderHistoryResponse {
    private String status;
    private LocalDateTime changedAt;
    private String comment;
}
