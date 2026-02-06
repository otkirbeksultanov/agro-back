package com.internal.agro.response.order;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FarmerOrderStatsResponse {
    
    // Summary counters
    private Long totalOrders;
    private Long pendingOrders;
    private Long processingOrders;
    private Long shippedOrders;
    private Long deliveredOrders;
    private Long cancelledOrders;
    
    // Financial metrics
    private Double totalRevenue;
    private Double averageOrderValue;
    
    // Customer metrics  
    private Long uniqueCustomers;
    private Long totalItemsSold;
    
    // Period comparison
    private Double revenueChange; // percentage change vs previous period
    private Long ordersChange;
    
    // Chart data: sales per day/week/month
    private List<SalesDataPoint> salesChart;
    
    // Top products
    private List<TopProductStat> topProducts;
    
    // Status distribution for pie chart
    private Map<String, Long> statusDistribution;
    
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class SalesDataPoint {
        private String label; // date string
        private Double revenue;
        private Long orders;
    }
    
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class TopProductStat {
        private Long productId;
        private String productTitle;
        private String imageUrl;
        private Long quantitySold;
        private Double revenue;
    }
}
