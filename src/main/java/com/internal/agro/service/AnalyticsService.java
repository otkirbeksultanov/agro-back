package com.internal.agro.service;

import com.internal.agro.response.AnalyticsOverviewResponse;

import java.util.List;

public interface AnalyticsService {
    List<Object> getTopProducts(Long farmerId);
    List<Object> getTrendingProducts(Long farmerId);
    byte[] getTopProductsChart(Long farmerId);
    byte[] getTrendingProductsChart(Long farmerId);
    AnalyticsOverviewResponse getAnalyticsOverview();
}

