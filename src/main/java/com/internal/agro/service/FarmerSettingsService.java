package com.internal.agro.service;


import com.internal.agro.dto.FarmerSettingsDTO;
import com.internal.agro.entity.farmer.*;
import com.internal.agro.entity.farmer.settings.NotificationChannel;
import com.internal.agro.entity.farmer.settings.NotificationEvent;
import com.internal.agro.entity.farmer.settings.ReportFormat;
import com.internal.agro.entity.farmer.settings.ReportFrequency;
import com.internal.agro.request.farmer.FarmerDeliveryOptionsRequest;
import com.internal.agro.request.farmer.FarmerFinanceSettingsRequest;
import com.internal.agro.request.farmer.FarmerNotificationSettingsRequest;

public interface FarmerSettingsService {
    FarmerDeliveryOptions updateDeliveryOptions(Long farmerId, FarmerDeliveryOptionsRequest req);
    FarmerNotificationSettings updateNotificationSettings(Long farmerId, FarmerNotificationSettingsRequest req);
    FarmerFinanceSettings updateFinanceSettings(Long farmerId, FarmerFinanceSettingsRequest req);

    FarmerDeliveryOptions getDeliveryOptions(Long farmerId);
    FarmerNotificationSettings getNotificationSettings(Long farmerId);
    FarmerFinanceSettings getFinanceSettings(Long farmerId);
}

