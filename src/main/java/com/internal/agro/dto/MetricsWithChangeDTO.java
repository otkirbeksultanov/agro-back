package com.internal.agro.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MetricsWithChangeDTO {
    private long customers;
    private long orderedItems;
    private double salesAmount;
    private long orders;
    private double customersChangePercent;
    private double orderedItemsChangePercent;
    private double salesAmountChangePercent;
    private double ordersChangePercent;
    private String periodType;
}
