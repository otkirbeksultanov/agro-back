package com.internal.agro.util;

import com.internal.agro.entity.farmer.FarmerDeliveryOptions;
import com.internal.agro.entity.farmer.FarmerFinanceSettings;
import com.internal.agro.entity.farmer.FarmerNotificationSettings;
import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.entity.farmer.settings.NotificationChannel;
import com.internal.agro.entity.farmer.settings.NotificationEvent;
import com.internal.agro.repository.FarmerDeliveryOptionsRepository;
import com.internal.agro.repository.FarmerFinanceSettingsRepository;
import com.internal.agro.repository.FarmerNotificationSettingsRepository;
import com.internal.agro.repository.FarmerProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class FarmerSettingsFacade {

    private final FarmerProfileRepository farmerRepo;
    private final FarmerDeliveryOptionsRepository deliveryRepo;
    private final FarmerNotificationSettingsRepository notificationRepo;
    private final FarmerFinanceSettingsRepository financeRepo;

    private FarmerProfile farmer(Long farmerId) {
        return farmerRepo.findById(farmerId)
                .orElseThrow(() -> new RuntimeException("Farmer not found: " + farmerId));
    }

    public FarmerDeliveryOptions delivery(Long farmerId) {
        return deliveryRepo.findByFarmer(farmer(farmerId))
                .orElse(FarmerDeliveryOptions.builder()
                        .farmer(farmer(farmerId))
                        .pickupFromFarm(false)
                        .localCourier(false)
                        .hubDelivery(false)
                        .intercity(false)
                        .maxDeliveryDistanceKm(0.0)
                        .build());
    }

    public FarmerNotificationSettings notifications(Long farmerId) {
        return notificationRepo.findByFarmer(farmer(farmerId))
                .orElse(FarmerNotificationSettings.builder()
                        .farmer(farmer(farmerId))
                        .events(Set.of())
                        .channels(Set.of())
                        .build());
    }

    public FarmerFinanceSettings finance(Long farmerId) {
        return financeRepo.findByFarmer(farmer(farmerId))
                .orElse(FarmerFinanceSettings.builder()
                        .farmer(farmer(farmerId))
                        .autoTransferToCard(false)
                        .keepOnMarketplaceBalance(true)
                        .minimumWithdrawalAmount(0.0)
                        .build());
    }

    public boolean canPickupFromFarm(Long farmerId) {
        return Boolean.TRUE.equals(delivery(farmerId).getPickupFromFarm());
    }

    public boolean canDeliverLocal(Long farmerId) {
        return Boolean.TRUE.equals(delivery(farmerId).getLocalCourier());
    }

    public boolean canDeliverViaHub(Long farmerId) {
        return Boolean.TRUE.equals(delivery(farmerId).getHubDelivery());
    }

    public boolean canDeliverIntercity(Long farmerId) {
        return Boolean.TRUE.equals(delivery(farmerId).getIntercity());
    }

    public double maxDeliveryDistance(Long farmerId) {
        return delivery(farmerId).getMaxDeliveryDistanceKm();
    }

    public boolean canDeliverToDistance(Long farmerId, double distanceKm) {
        Double max = delivery(farmerId).getMaxDeliveryDistanceKm();
        return max != null && distanceKm <= max;
    }

    public boolean shouldNotify(Long farmerId, NotificationEvent event) {
        return notifications(farmerId).getEvents().contains(event);
    }

    public boolean allowsChannel(Long farmerId, NotificationChannel channel) {
        return notifications(farmerId).getChannels().contains(channel);
    }

    public boolean shouldSendEmail(Long farmerId) {
        return allowsChannel(farmerId, NotificationChannel.EMAIL);
    }

    public boolean shouldSendSms(Long farmerId) {
        return allowsChannel(farmerId, NotificationChannel.SMS);
    }

    public boolean shouldSendPush(Long farmerId) {
        return allowsChannel(farmerId, NotificationChannel.PUSH);
    }

    public boolean autoTransfer(Long farmerId) {
        return Boolean.TRUE.equals(finance(farmerId).getAutoTransferToCard());
    }

    public boolean keepBalance(Long farmerId) {
        return Boolean.TRUE.equals(finance(farmerId).getKeepOnMarketplaceBalance());
    }

    public String getDefaultCard(Long farmerId) {
        return finance(farmerId).getDefaultCardNumber();
    }

    public double minWithdrawal(Long farmerId) {
        return finance(farmerId).getMinimumWithdrawalAmount();
    }

    public boolean canWithdraw(Long farmerId, double amount) {
        return amount >= finance(farmerId).getMinimumWithdrawalAmount();
    }
}
