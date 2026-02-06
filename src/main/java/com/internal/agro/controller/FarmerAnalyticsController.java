package com.internal.agro.controller;

import com.internal.agro.response.AnalyticsOverviewResponse;
import com.internal.agro.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/farmer/analytics")
@RequiredArgsConstructor
@PreAuthorize("hasRole('FARMER')")
public class FarmerAnalyticsController {
    
    private final AnalyticsService analyticsService;
    
    @GetMapping("/overview")
    public ResponseEntity<AnalyticsOverviewResponse> getAnalyticsOverview() {
        return ResponseEntity.ok(analyticsService.getAnalyticsOverview());
    }
}
