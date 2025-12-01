package com.internal.agro.dto;

import com.internal.agro.entity.farmer.settings.NotificationChannel;
import com.internal.agro.entity.farmer.settings.NotificationEvent;
import com.internal.agro.entity.farmer.settings.ReportFormat;
import com.internal.agro.entity.farmer.settings.ReportFrequency;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FarmerSettingsDTO {

    private Long id;

    private Boolean autoTransferToCard;
    private Boolean keepOnMarketplaceBalance;
    private String defaultCardNumber;
    private Double minimumWithdrawalAmount;

    @Builder.Default
    private Set<NotificationEvent> notificationEvents = new HashSet<>();

    @Builder.Default
    private Set<NotificationChannel> notificationChannels = new HashSet<>();

    private Boolean autoJoinMarketplaceCampaigns;
    private Double maxAllowedDiscountPercent;

    private ReportFormat reportFormat;
    private ReportFrequency reportFrequency;
    private Boolean includeSalesData;
    private Boolean includeReturnsData;
    private Boolean includeCommissionData;
    private Boolean includeBalanceData;
}

