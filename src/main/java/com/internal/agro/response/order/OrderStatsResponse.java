package com.internal.agro.response.order;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderStatsResponse {
    private Long total;
    private Long active;
    private Long delivered;
    private Long cancelled;
}
