package com.internal.agro.dto;

import com.internal.agro.entity.farmer.settings.NotificationChannel;
import com.internal.agro.entity.farmer.settings.NotificationEvent;
import com.internal.agro.entity.farmer.settings.ReportFormat;
import com.internal.agro.entity.farmer.settings.ReportFrequency;
import lombok.Data;

import java.util.Set;

@Data
public class FarmerSettingsDTO {

    private Long id;

    private Boolean autoTransferToCard;
    private Boolean keepOnMarketplaceBalance;
    private String defaultCardNumber;
    private Double minimumWithdrawalAmount;

    private Set<NotificationEvent> notificationEvents;
    private Set<NotificationChannel> notificationChannels;

    private Boolean autoJoinMarketplaceCampaigns;
    private Double maxAllowedDiscountPercent;

    private ReportFormat reportFormat;
    private ReportFrequency reportFrequency;
    private Boolean includeSalesData;
    private Boolean includeReturnsData;
    private Boolean includeCommissionData;
    private Boolean includeBalanceData;
}

