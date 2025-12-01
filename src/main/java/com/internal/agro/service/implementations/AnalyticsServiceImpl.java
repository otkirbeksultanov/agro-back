package com.internal.agro.service.implementations;

import com.internal.agro.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;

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
}

