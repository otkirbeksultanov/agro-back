package com.internal.agro.service;

import com.internal.agro.dto.SalesDataDTO;
import com.internal.agro.dto.TotalMetricsDTO;
import com.internal.agro.entity.farmer.FarmerProfile;

import java.util.Map;

public interface SalesService {
    SalesDataDTO getSalesData(String period);
}
