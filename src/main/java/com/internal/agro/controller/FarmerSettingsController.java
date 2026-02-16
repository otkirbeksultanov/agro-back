package com.internal.agro.controller;

import com.internal.agro.entity.farmer.*;
import com.internal.agro.mapper.FarmerSettingsMapper;
import com.internal.agro.request.farmer.FarmerDeliveryOptionsRequest;
import com.internal.agro.request.farmer.FarmerFinanceSettingsRequest;
import com.internal.agro.request.farmer.FarmerNotificationSettingsRequest;
import com.internal.agro.response.farmer.FarmerDeliveryOptionsResponse;
import com.internal.agro.response.farmer.FarmerFinanceSettingsResponse;
import com.internal.agro.response.farmer.FarmerNotificationSettingsResponse;
import com.internal.agro.service.FarmerSettingsService;
import com.internal.agro.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/farmer/settings")
@PreAuthorize("hasRole('FARMER')")
@RequiredArgsConstructor
public class FarmerSettingsController {

    private final FarmerSettingsService service;
    private final FarmerSettingsMapper mapper;
    private final SecurityUtils securityUtils;

    @PutMapping("/delivery")
    public FarmerDeliveryOptionsResponse updateDelivery(@RequestBody FarmerDeliveryOptionsRequest req) {
        Long farmerId = getCurrentFarmerId();
        return mapper.toDeliveryResponse(service.updateDeliveryOptions(farmerId, req));
    }

    @GetMapping("/delivery")
    public FarmerDeliveryOptionsResponse getDelivery() {
        return mapper.toDeliveryResponse(service.getDeliveryOptions(getCurrentFarmerId()));
    }

    @PutMapping("/notifications")
    public FarmerNotificationSettingsResponse updateNotifications(@RequestBody FarmerNotificationSettingsRequest req) {
        Long farmerId = getCurrentFarmerId();
        return mapper.toNotificationResponse(service.updateNotificationSettings(farmerId, req));
    }

    @GetMapping("/notifications")
    public FarmerNotificationSettingsResponse getNotifications() {
        return mapper.toNotificationResponse(service.getNotificationSettings(getCurrentFarmerId()));
    }

    @PutMapping("/finance")
    public FarmerFinanceSettingsResponse updateFinance(@RequestBody FarmerFinanceSettingsRequest req) {
        Long farmerId = getCurrentFarmerId();
        return mapper.toFinanceResponse(service.updateFinanceSettings(farmerId, req));
    }

    @GetMapping("/finance")
    public FarmerFinanceSettingsResponse getFinance() {
        return mapper.toFinanceResponse(service.getFinanceSettings(getCurrentFarmerId()));
    }

    private Long getCurrentFarmerId() {
        return securityUtils.getCurrentFarmer().getId();
    }
}
