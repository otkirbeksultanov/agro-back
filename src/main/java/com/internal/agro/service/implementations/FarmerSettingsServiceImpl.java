package com.internal.agro.service.implementations;

import com.internal.agro.entity.farmer.*;
import com.internal.agro.mapper.FarmerSettingsMapper;
import com.internal.agro.repository.*;
import com.internal.agro.request.farmer.FarmerDeliveryOptionsRequest;
import com.internal.agro.request.farmer.FarmerFinanceSettingsRequest;
import com.internal.agro.request.farmer.FarmerNotificationSettingsRequest;
import com.internal.agro.service.FarmerSettingsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FarmerSettingsServiceImpl implements FarmerSettingsService {

    private final FarmerProfileRepository farmerRepo;
    private final FarmerDeliveryOptionsRepository deliveryRepo;
    private final FarmerNotificationSettingsRepository notificationRepo;
    private final FarmerFinanceSettingsRepository financeRepo;

    private final FarmerSettingsMapper mapper;

    @Override
    @Transactional
    public FarmerDeliveryOptions updateDeliveryOptions(Long farmerId, FarmerDeliveryOptionsRequest req) {

        FarmerProfile farmer = farmerRepo.findById(farmerId)
                .orElseThrow(() -> new RuntimeException("Farmer not found"));

        FarmerDeliveryOptions options = deliveryRepo.findByFarmer(farmer)
                .orElse(FarmerDeliveryOptions.builder().farmer(farmer).build());

        mapper.updateDeliveryFromRequest(req, options);

        return deliveryRepo.save(options);
    }

    @Override
    public FarmerDeliveryOptions getDeliveryOptions(Long farmerId) {
        FarmerProfile farmer = farmerRepo.findById(farmerId)
                .orElseThrow(() -> new RuntimeException("Farmer not found"));

        return deliveryRepo.findByFarmer(farmer)
                .orElse(FarmerDeliveryOptions.builder().farmer(farmer).build());
    }

    @Override
    @Transactional
    public FarmerNotificationSettings updateNotificationSettings(Long farmerId, FarmerNotificationSettingsRequest req) {

        FarmerProfile farmer = farmerRepo.findById(farmerId)
                .orElseThrow(() -> new RuntimeException("Farmer not found"));

        FarmerNotificationSettings settings = notificationRepo.findByFarmer(farmer)
                .orElse(FarmerNotificationSettings.builder().farmer(farmer).build());

        mapper.updateNotificationFromRequest(req, settings);

        return notificationRepo.save(settings);
    }

    @Override
    public FarmerNotificationSettings getNotificationSettings(Long farmerId) {
        FarmerProfile farmer = farmerRepo.findById(farmerId)
                .orElseThrow(() -> new RuntimeException("Farmer not found"));

        return notificationRepo.findByFarmer(farmer)
                .orElse(FarmerNotificationSettings.builder().farmer(farmer).build());
    }

    @Override
    @Transactional
    public FarmerFinanceSettings updateFinanceSettings(Long farmerId, FarmerFinanceSettingsRequest req) {

        FarmerProfile farmer = farmerRepo.findById(farmerId)
                .orElseThrow(() -> new RuntimeException("Farmer not found"));

        FarmerFinanceSettings settings = financeRepo.findByFarmer(farmer)
                .orElse(FarmerFinanceSettings.builder().farmer(farmer).build());

        mapper.updateFinanceFromRequest(req, settings);

        return financeRepo.save(settings);
    }

    @Override
    public FarmerFinanceSettings getFinanceSettings(Long farmerId) {
        FarmerProfile farmer = farmerRepo.findById(farmerId)
                .orElseThrow(() -> new RuntimeException("Farmer not found"));

        return financeRepo.findByFarmer(farmer)
                .orElse(FarmerFinanceSettings.builder().farmer(farmer).build());
    }
}
