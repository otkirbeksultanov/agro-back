package com.internal.agro.entity.farmer;


import com.internal.agro.entity.farmer.settings.NotificationChannel;
import com.internal.agro.entity.farmer.settings.NotificationEvent;
import com.internal.agro.entity.farmer.settings.ReportFormat;
import com.internal.agro.entity.farmer.settings.ReportFrequency;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;


@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FarmerSettings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    private FarmerProfile farmer;

    @Builder.Default
    private Boolean autoTransferToCard = true;

    @Builder.Default
    private Boolean keepOnMarketplaceBalance = false;

    private String defaultCardNumber;

    @Builder.Default
    private Double minimumWithdrawalAmount = 0.0;

    @ElementCollection(fetch = FetchType.EAGER)
    @Enumerated(EnumType.STRING)
    private Set<NotificationEvent> notificationEvents = new HashSet<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @Enumerated(EnumType.STRING)
    private Set<NotificationChannel> notificationChannels = new HashSet<>();

    @Builder.Default
    private Boolean autoJoinMarketplaceCampaigns = false;

    @Builder.Default
    private Double maxAllowedDiscountPercent = 50.0;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private ReportFormat reportFormat = ReportFormat.PDF;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private ReportFrequency reportFrequency = ReportFrequency.WEEKLY;

    @Builder.Default
    private Boolean includeSalesData = true;

    @Builder.Default
    private Boolean includeReturnsData = true;

    @Builder.Default
    private Boolean includeCommissionData = true;

    @Builder.Default
    private Boolean includeBalanceData = true;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();
}
