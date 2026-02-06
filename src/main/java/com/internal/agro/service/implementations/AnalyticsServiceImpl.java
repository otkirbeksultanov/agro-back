package com.internal.agro.service.implementations;

import com.internal.agro.response.AnalyticsOverviewResponse;
import com.internal.agro.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AnalyticsServiceImpl implements AnalyticsService {

    @Value("${analytics.url}")
    private String analyticsUrl;

    private final RestTemplate restTemplate;

    public List<Object> getTopProducts(Long farmerId) {
        String url = analyticsUrl + "/analytics/products/top?farmer_id=" + farmerId;
        ResponseEntity<List<Object>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<Object>>() {}
        );
        return response.getBody();
    }

    public List<Object> getTrendingProducts(Long farmerId) {
        String url = analyticsUrl + "/analytics/products/trending?farmer_id=" + farmerId;
        ResponseEntity<List<Object>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<Object>>() {}
        );
        return response.getBody();
    }

    public byte[] getTopProductsChart(Long farmerId) {
        String url = analyticsUrl + "/analytics/products/top-chart?farmer_id=" + farmerId;
        ResponseEntity<byte[]> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                byte[].class
        );
        return response.getBody();
    }

    public byte[] getTrendingProductsChart(Long farmerId) {
        String url = analyticsUrl + "/analytics/products/trending-chart?farmer_id=" + farmerId;
        ResponseEntity<byte[]> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                byte[].class
        );
        return response.getBody();
    }

    @Override
    public AnalyticsOverviewResponse getAnalyticsOverview() {
        // Mock data for analytics overview
        List<AnalyticsOverviewResponse.TrendingProduct> trendingProducts = List.of(
                AnalyticsOverviewResponse.TrendingProduct.builder()
                        .id(1L).title("Яблоки Голден").slug("apples").image(null)
                        .views(1250L).orders(48L).revenue(156000L).trend(23.0).build(),
                AnalyticsOverviewResponse.TrendingProduct.builder()
                        .id(2L).title("Мёд натуральный").slug("honey").image(null)
                        .views(980L).orders(35L).revenue(210000L).trend(18.0).build(),
                AnalyticsOverviewResponse.TrendingProduct.builder()
                        .id(3L).title("Картофель свежий").slug("potatoes").image(null)
                        .views(850L).orders(62L).revenue(93000L).trend(12.0).build()
        );

        List<AnalyticsOverviewResponse.CategoryStat> categoryStats = List.of(
                AnalyticsOverviewResponse.CategoryStat.builder()
                        .categoryId(1L).categoryName("Фрукты").productCount(12).orderCount(156L).revenue(468000L).percentage(35.0).build(),
                AnalyticsOverviewResponse.CategoryStat.builder()
                        .categoryId(2L).categoryName("Овощи").productCount(18).orderCount(198L).revenue(396000L).percentage(28.0).build(),
                AnalyticsOverviewResponse.CategoryStat.builder()
                        .categoryId(3L).categoryName("Молочные продукты").productCount(8).orderCount(124L).revenue(248000L).percentage(18.0).build()
        );

        Map<Integer, Long> peakHours = new HashMap<>();
        peakHours.put(12, 520L);
        peakHours.put(18, 580L);
        peakHours.put(19, 620L);
        peakHours.put(20, 480L);

        Map<String, Long> peakDays = new HashMap<>();
        peakDays.put("Пн", 1200L);
        peakDays.put("Вт", 1450L);
        peakDays.put("Ср", 1380L);
        peakDays.put("Чт", 1520L);
        peakDays.put("Пт", 1890L);
        peakDays.put("Сб", 2340L);
        peakDays.put("Вс", 2180L);

        return AnalyticsOverviewResponse.builder()
                .totalViews(12450L)
                .viewsChange(15.3)
                .conversionRate(4.2)
                .conversionChange(0.8)
                .averageOrderValue(15600L)
                .aovChange(-2.1)
                .returnCustomerRate(28.5)
                .returnChange(5.2)
                .trendingProducts(trendingProducts)
                .categoryStats(categoryStats)
                .peakHours(peakHours)
                .peakDays(peakDays)
                .build();
    }
}


