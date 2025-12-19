package com.internal.agro.controller;

import com.internal.agro.dto.SalesDataDTO;
import com.internal.agro.dto.TotalMetricsDTO;
import com.internal.agro.service.SalesService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/v1/sales")
@RequiredArgsConstructor
public class SalesController {

    private final SalesService salesService;

    @GetMapping
    public ResponseEntity<SalesDataDTO> getSalesData(
            @RequestParam(defaultValue = "monthly") String period) {

        SalesDataDTO salesData = salesService.getSalesData(period);
        return ResponseEntity.ok(salesData);
    }
}


