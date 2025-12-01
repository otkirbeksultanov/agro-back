package com.internal.agro.controller;

import com.internal.agro.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/top-products")
    public ResponseEntity<?> getTopProducts(@RequestParam Long farmerId) {
        return ResponseEntity.ok(analyticsService.getTopProducts(farmerId));
    }

    @GetMapping("/trending-products")
    public ResponseEntity<?> getTrendingProducts(@RequestParam Long farmerId) {
        return ResponseEntity.ok(analyticsService.getTrendingProducts(farmerId));
    }

    @GetMapping("/top-products/chart")
    public ResponseEntity<byte[]> getTopProductsChart(@RequestParam Long farmerId) {
        byte[] chart = analyticsService.getTopProductsChart(farmerId);
        return ResponseEntity.ok()
                .header("Content-Type", "image/png")
                .body(chart);
    }

    @GetMapping("/trending-products/chart")
    public ResponseEntity<byte[]> getTrendingProductsChart(@RequestParam Long farmerId) {
        byte[] chart = analyticsService.getTrendingProductsChart(farmerId);
        return ResponseEntity.ok()
                .header("Content-Type", "image/png")
                .body(chart);
    }
}
