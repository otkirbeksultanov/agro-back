package com.internal.agro.listener.implementation;

import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.entity.farmer.settings.NotificationChannel;
import com.internal.agro.entity.farmer.settings.NotificationEvent;
import com.internal.agro.entity.notification.Notification;
import com.internal.agro.entity.order.Order;
import com.internal.agro.entity.order.OrderItem;
import com.internal.agro.entity.order.SubOrder;
import com.internal.agro.entity.product.Product;
import com.internal.agro.listener.OrderEventListener;
import com.internal.agro.repository.NotificationRepository;
import com.internal.agro.service.FarmerSettingsService;
import com.internal.agro.service.NotificationService;
import com.internal.agro.util.FarmerSettingsFacade;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
@Service
@RequiredArgsConstructor
public class LowStockNotificationListener implements OrderEventListener {

    private final NotificationRepository notificationRepository;
    private final NotificationService notificationService;
    private final FarmerSettingsFacade farmerSettingsFacade;

    private static final int LOW_STOCK_THRESHOLD = 5;

    @Override
    public void onOrderCreated(Order order) {
        Map<FarmerProfile, List<Product>> lowStockByFarmer = order.getSubOrders().stream()
                .collect(Collectors.toMap(
                        SubOrder::getFarmer,
                        subOrder -> subOrder.getItems().stream()
                                .map(OrderItem::getProduct)
                                .filter(product -> product.getStockQuantity() > 0 && product.getStockQuantity() <= LOW_STOCK_THRESHOLD)
                                .collect(Collectors.toList()),
                        (list1, list2) -> { list1.addAll(list2); return list1; } // объединяем товары если фермер повторяется
                ));

        lowStockByFarmer.forEach((farmer, products) -> {

            Long farmerId = farmer.getId();

            if (!farmerSettingsFacade.shouldNotify(farmerId, NotificationEvent.LOW_STOCK)) {
                return;
            }

            if (!farmerSettingsFacade.allowsChannel(farmerId, NotificationChannel.PUSH)) {
                return;
            }

            String message = products.stream()
                    .map(p -> p.getTitle() + " - осталось " + p.getStockQuantity() + " шт.")
                    .collect(Collectors.joining("\n"));

            Notification notification = Notification.builder()
                    .recipient(farmer)
                    .title("Низкий остаток товара")
                    .message(message)
                    .read(false)
                    .build();

            notificationRepository.save(notification);
            notificationService.sendOrderNotification(farmer, notification);
        });
    }
}
