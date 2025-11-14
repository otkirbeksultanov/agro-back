package com.internal.agro.service.implementations;

import com.internal.agro.dto.FarmerSettingsDTO;
import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.entity.farmer.FarmerSettings;
import com.internal.agro.entity.farmer.settings.NotificationChannel;
import com.internal.agro.entity.farmer.settings.NotificationEvent;
import com.internal.agro.entity.farmer.settings.ReportFormat;
import com.internal.agro.entity.farmer.settings.ReportFrequency;
import com.internal.agro.mapper.FarmerSettingsMapper;
import com.internal.agro.repository.FarmerSettingsRepository;
import com.internal.agro.service.FarmerSettingsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class FarmerSettingsServiceImpl implements FarmerSettingsService {

    private final FarmerSettingsRepository settingsRepository;
    private final FarmerSettingsMapper farmerSettingsMapper;

    @Override
    public FarmerSettings getSettings(FarmerProfile farmer) {
        return settingsRepository.findByFarmer(farmer)
                .orElseGet(() -> settingsRepository.save(FarmerSettings.builder()
                        .farmer(farmer)
                        .build()));
    }

    public boolean isAutoTransferToCard(FarmerProfile farmer) {
        return Optional.ofNullable(getSettings(farmer).getAutoTransferToCard()).orElse(true);
    }

    public boolean isKeepOnMarketplaceBalance(FarmerProfile farmer) {
        return Optional.ofNullable(getSettings(farmer).getKeepOnMarketplaceBalance()).orElse(false);
    }

    public String getDefaultCardNumber(FarmerProfile farmer) {
        return getSettings(farmer).getDefaultCardNumber();
    }

    public double getMinimumWithdrawalAmount(FarmerProfile farmer) {
        return Optional.ofNullable(getSettings(farmer).getMinimumWithdrawalAmount()).orElse(0.0);
    }

    public boolean isNotificationEventEnabled(FarmerProfile farmer, NotificationEvent event) {
        return getSettings(farmer).getNotificationEvents().contains(event);
    }

    public boolean isNotificationChannelEnabled(FarmerProfile farmer, NotificationChannel channel) {
        return getSettings(farmer).getNotificationChannels().contains(channel);
    }

    public boolean isNotificationEnabled(FarmerProfile farmer, NotificationEvent event, NotificationChannel channel) {
        return isNotificationEventEnabled(farmer, event) && isNotificationChannelEnabled(farmer, channel);
    }

    public boolean isAutoJoinMarketplaceCampaigns(FarmerProfile farmer) {
        return Optional.ofNullable(getSettings(farmer).getAutoJoinMarketplaceCampaigns()).orElse(false);
    }

    public double getMaxAllowedDiscountPercent(FarmerProfile farmer) {
        return Optional.ofNullable(getSettings(farmer).getMaxAllowedDiscountPercent()).orElse(50.0);
    }

    public ReportFormat getReportFormat(FarmerProfile farmer) {
        return Optional.ofNullable(getSettings(farmer).getReportFormat()).orElse(ReportFormat.PDF);
    }

    public ReportFrequency getReportFrequency(FarmerProfile farmer) {
        return Optional.ofNullable(getSettings(farmer).getReportFrequency()).orElse(ReportFrequency.WEEKLY);
    }

    public boolean includeSalesData(FarmerProfile farmer) {
        return Optional.ofNullable(getSettings(farmer).getIncludeSalesData()).orElse(true);
    }

    public boolean includeReturnsData(FarmerProfile farmer) {
        return Optional.ofNullable(getSettings(farmer).getIncludeReturnsData()).orElse(true);
    }

    public boolean includeCommissionData(FarmerProfile farmer) {
        return Optional.ofNullable(getSettings(farmer).getIncludeCommissionData()).orElse(true);
    }

    public boolean includeBalanceData(FarmerProfile farmer) {
        return Optional.ofNullable(getSettings(farmer).getIncludeBalanceData()).orElse(true);
    }

    @Override
    public FarmerSettingsDTO updateSettings(FarmerProfile farmer, FarmerSettingsDTO dto) {
        FarmerSettings existing = getSettings(farmer);
        farmerSettingsMapper.updateFromDto(dto, existing);
        existing.setUpdatedAt(LocalDateTime.now());
        settingsRepository.save(existing);

        return farmerSettingsMapper.toDto(existing);
    }
}
