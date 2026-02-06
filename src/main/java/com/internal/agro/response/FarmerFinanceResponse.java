package com.internal.agro.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FarmerFinanceResponse {
    
    private Double currentBalance;
    private Double totalEarnings;
    private Double totalCommission;
    private Double pendingAmount;
    private Long totalTransactions;
    
    // Monthly stats
    private Double thisMonthEarnings;
    private Double lastMonthEarnings;
    private Double earningsChange; // percentage
    
    // Chart data for last 6 months
    private List<MonthlyEarning> monthlyChart;
    
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class MonthlyEarning {
        private String month;
        private Double earnings;
        private Double commission;
    }
}
