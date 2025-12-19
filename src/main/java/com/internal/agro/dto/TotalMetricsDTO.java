package com.internal.agro.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TotalMetricsDTO {
    private long totalCustomers;
    private long totalOrderedItems;
    private double totalSalesAmount;
    private long totalOrders;
}
