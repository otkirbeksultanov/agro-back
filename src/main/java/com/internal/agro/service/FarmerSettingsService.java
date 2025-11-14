package com.internal.agro.service;


import com.internal.agro.dto.FarmerSettingsDTO;
import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.entity.farmer.FarmerSettings;
import com.internal.agro.entity.farmer.settings.NotificationChannel;
import com.internal.agro.entity.farmer.settings.NotificationEvent;
import com.internal.agro.entity.farmer.settings.ReportFormat;
import com.internal.agro.entity.farmer.settings.ReportFrequency;

public interface FarmerSettingsService {

    FarmerSettings getSettings(FarmerProfile farmer);

    boolean isAutoTransferToCard(FarmerProfile farmer);

    boolean isKeepOnMarketplaceBalance(FarmerProfile farmer);

    String getDefaultCardNumber(FarmerProfile farmer);

    double getMinimumWithdrawalAmount(FarmerProfile farmer);

    boolean isNotificationEventEnabled(FarmerProfile farmer, NotificationEvent event);

    boolean isNotificationChannelEnabled(FarmerProfile farmer, NotificationChannel channel);

    boolean isNotificationEnabled(FarmerProfile farmer, NotificationEvent event, NotificationChannel channel);

    boolean isAutoJoinMarketplaceCampaigns(FarmerProfile farmer);

    double getMaxAllowedDiscountPercent(FarmerProfile farmer);

    ReportFormat getReportFormat(FarmerProfile farmer);

    ReportFrequency getReportFrequency(FarmerProfile farmer);

    boolean includeSalesData(FarmerProfile farmer);

    boolean includeReturnsData(FarmerProfile farmer);

    boolean includeCommissionData(FarmerProfile farmer);

    boolean includeBalanceData(FarmerProfile farmer);

    FarmerSettingsDTO updateSettings(FarmerProfile farmerProfile, FarmerSettingsDTO farmerSettingsDTO);
}
