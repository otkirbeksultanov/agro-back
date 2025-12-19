package com.internal.agro.controller;

import com.internal.agro.dto.MetricsWithChangeDTO;
import com.internal.agro.dto.TotalMetricsDTO;
import com.internal.agro.service.MetricsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/metrics")
public class MetricsController {

    private final MetricsService metricsService;

    @GetMapping
    public ResponseEntity<TotalMetricsDTO> getTotalMetrics() {
        TotalMetricsDTO totalMetrics = metricsService.getTotalMetrics();
        return ResponseEntity.ok(totalMetrics);
    }

    @GetMapping("/change")
    public ResponseEntity<MetricsWithChangeDTO> getMetricsWithChange(
            @RequestParam(defaultValue = "weekly") String periodType) {
        MetricsWithChangeDTO metrics = metricsService.getMetricsWithChange(periodType);
        return ResponseEntity.ok(metrics);
    }
}
