package com.internal.agro.controller;

import com.internal.agro.dto.FarmerSettingsDTO;
import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.entity.farmer.FarmerSettings;
import com.internal.agro.mapper.FarmerSettingsMapper;
import com.internal.agro.service.FarmerSettingsService;
import com.internal.agro.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/farmer/settings")
public class FarmerSettingsController {

    private final FarmerSettingsService farmerSettingsService;
    private final SecurityUtils securityUtils;
    private final FarmerSettingsMapper farmerSettingsMapper;

    @GetMapping
    public FarmerSettingsDTO getMySettings() {
        FarmerProfile farmer = securityUtils.getCurrentFarmer();
        return farmerSettingsMapper.toDto(farmerSettingsService.getSettings(farmer));
    }

    @PutMapping
    public FarmerSettingsDTO updateSettings(FarmerSettingsDTO farmerSettingsDTO) {
        FarmerProfile farmerProfile = securityUtils.getCurrentFarmer();
        return farmerSettingsService.updateSettings(farmerProfile, farmerSettingsDTO);
    }
}
