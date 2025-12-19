package com.internal.agro.service;

import com.internal.agro.dto.MetricsWithChangeDTO;
import com.internal.agro.dto.TotalMetricsDTO;

public interface MetricsService {
    TotalMetricsDTO getTotalMetrics();
    MetricsWithChangeDTO getMetricsWithChange(String periodType);
}
