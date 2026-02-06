package com.internal.agro.response;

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
public class AnalyticsOverviewResponse {
    private Long totalViews;
    private Double viewsChange;
    private Double conversionRate;
    private Double conversionChange;
    private Long averageOrderValue;
    private Double aovChange;
    private Double returnCustomerRate;
    private Double returnChange;
    private List<TrendingProduct> trendingProducts;
    private List<CategoryStat> categoryStats;
    private Map<Integer, Long> peakHours;
    private Map<String, Long> peakDays;
    
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class TrendingProduct {
        private Long id;
        private String title;
        private String slug;
        private String image;
        private Long views;
        private Long orders;
        private Long revenue;
        private Double trend;
    }
    
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class CategoryStat {
        private Long categoryId;
        private String categoryName;
        private Integer productCount;
        private Long orderCount;
        private Long revenue;
        private Double percentage;
    }
}
