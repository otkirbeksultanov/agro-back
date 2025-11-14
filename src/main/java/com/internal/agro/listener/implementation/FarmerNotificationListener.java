package com.internal.agro.listener.implementation;

import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.entity.farmer.settings.NotificationChannel;
import com.internal.agro.entity.farmer.settings.NotificationEvent;
import com.internal.agro.entity.notification.Notification;
import com.internal.agro.entity.order.Order;
import com.internal.agro.entity.order.OrderItem;
import com.internal.agro.listener.OrderEventListener;
import com.internal.agro.repository.NotificationRepository;
import com.internal.agro.service.FarmerSettingsService;
import com.internal.agro.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FarmerNotificationListener implements OrderEventListener {

    private final NotificationRepository notificationRepository;
    private final NotificationService notificationService;
    private final FarmerSettingsService farmerSettingsService;

    @Override
    public void onOrderCreated(Order order) {
        Map<FarmerProfile, List<OrderItem>> itemsByFarmer = order.getItems().stream()
                .collect(Collectors.groupingBy(OrderItem::getFarmer));

        itemsByFarmer.forEach((farmer, items) -> {
            if (!farmerSettingsService.isNotificationEnabled(farmer,
                    NotificationEvent.NEW_ORDERS,
                    NotificationChannel.PUSH)) {
                return;
            }

            String message = items.stream()
                    .map(item -> item.getProduct().getTitle() + " - " + item.getQuantity() + " шт.")
                    .collect(Collectors.joining("\n"));

            Notification notification = Notification.builder()
                    .recipient(farmer)
                    .title("Новый заказ")
                    .message(message)
                    .read(false)
                    .build();

            notificationRepository.save(notification);
            notificationService.sendOrderNotification(farmer, notification);
        });
    }
}
