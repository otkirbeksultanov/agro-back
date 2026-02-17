package com.internal.agro.service.implementations;

import com.internal.agro.dto.NotificationDto;
import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.entity.farmer.settings.NotificationChannel;
import com.internal.agro.entity.farmer.settings.NotificationEvent;
import com.internal.agro.entity.notification.Notification;
import com.internal.agro.entity.product.Product;
import com.internal.agro.repository.NotificationRepository;
import com.internal.agro.service.MailService;
import com.internal.agro.service.NotificationService;
import com.internal.agro.util.FarmerSettingsFacade;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final SimpMessagingTemplate messagingTemplate;
    private final NotificationRepository notificationRepository;
    private final FarmerSettingsFacade farmerSettingsFacade;
    private final MailService mailService;

    @Override
    public void sendOrderNotification(FarmerProfile farmer, Notification notification) {
        NotificationDto dto = NotificationDto.builder()
                .title(notification.getTitle())
                .message(notification.getMessage())
                .build();

        messagingTemplate.convertAndSend("/topic/notifications/" + farmer.getId(), dto);
    }

    @Override
    public void sendNewOrderNotification(FarmerProfile farmer, Long orderId, Double amount) {
        Long farmerId = farmer.getId();

        // 1. Check if NEW_ORDERS event is enabled
        if (!farmerSettingsFacade.shouldNotify(farmerId, NotificationEvent.NEW_ORDERS)) {
            return;
        }

        String title = "Новый заказ №" + orderId;
        String message = "Вы получили новый заказ на сумму " + amount + " ₸. Проверьте детали в кабинете.";

        // 2. If PUSH channel is enabled, save to DB and send via WebSocket
        if (farmerSettingsFacade.allowsChannel(farmerId, NotificationChannel.PUSH)) {
            Notification notification = Notification.builder()
                    .title(title)
                    .message(message)
                    .recipient(farmer)
                    .read(false)
                    .createdAt(LocalDateTime.now())
                    .build();
            notificationRepository.save(notification);
            sendOrderNotification(farmer, notification);
        }

        // 3. If EMAIL channel is enabled, send HTML email
        if (farmerSettingsFacade.allowsChannel(farmerId, NotificationChannel.EMAIL)) {
            Map<String, Object> vars = new HashMap<>();
            vars.put("farmerName", farmer.getOfficialContactFio() != null ? farmer.getOfficialContactFio() : "Партнер");
            vars.put("orderId", orderId);
            vars.put("amount", amount);
            vars.put("date", LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")));

            mailService.sendHtmlMessage(farmer.getContactEmail(), title, "order-notification", vars);
        }
    }

    @Override
    public void sendLowStockNotification(FarmerProfile farmer, Product product) {
        Long farmerId = farmer.getId();

        // 1. Check if LOW_STOCK event is enabled
        if (!farmerSettingsFacade.shouldNotify(farmerId, NotificationEvent.LOW_STOCK)) {
            return;
        }

        String title = "Внимание: Низкий остаток";
        String message = "Товар '" + product.getTitle() + "' почти закончился (осталось " + product.getStockQuantity() + " ед.).";

        // 2. PUSH
        if (farmerSettingsFacade.allowsChannel(farmerId, NotificationChannel.PUSH)) {
            Notification notification = Notification.builder()
                    .title(title)
                    .message(message)
                    .recipient(farmer)
                    .read(false)
                    .createdAt(LocalDateTime.now())
                    .build();
            notificationRepository.save(notification);
            sendOrderNotification(farmer, notification);
        }

        // 3. EMAIL
        if (farmerSettingsFacade.allowsChannel(farmerId, NotificationChannel.EMAIL)) {
            Map<String, Object> vars = new HashMap<>();
            vars.put("farmerName", farmer.getOfficialContactFio() != null ? farmer.getOfficialContactFio() : "Партнер");
            vars.put("productTitle", product.getTitle());
            vars.put("quantity", product.getStockQuantity());

            mailService.sendHtmlMessage(farmer.getContactEmail(), title, "low-stock-notification", vars);
        }
    }
    @Override
    public void sendNewReviewNotification(FarmerProfile farmer, Product product, Integer rating, String comment) {
        Long farmerId = farmer.getId();

        // 1. Check if NEW_REVIEWS event is enabled
        if (!farmerSettingsFacade.shouldNotify(farmerId, NotificationEvent.NEW_REVIEWS)) {
            return;
        }

        String title = "Новый отзыв: " + product.getTitle();
        String message = "Оценка: " + rating + "★. " + (comment != null && comment.length() > 50 ? comment.substring(0, 50) + "..." : comment);

        // 2. PUSH
        if (farmerSettingsFacade.allowsChannel(farmerId, NotificationChannel.PUSH)) {
            Notification notification = Notification.builder()
                    .title(title)
                    .message(message)
                    .recipient(farmer)
                    .read(false)
                    .createdAt(LocalDateTime.now())
                    .build();
            notificationRepository.save(notification);
            sendOrderNotification(farmer, notification);
        }

        // 3. EMAIL
        if (farmerSettingsFacade.allowsChannel(farmerId, NotificationChannel.EMAIL)) {
            Map<String, Object> vars = new HashMap<>();
            vars.put("farmerName", farmer.getOfficialContactFio() != null ? farmer.getOfficialContactFio() : "Партнер");
            vars.put("productTitle", product.getTitle());
            vars.put("rating", rating);
            vars.put("comment", comment);
            vars.put("date", LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")));

            mailService.sendHtmlMessage(farmer.getContactEmail(), title, "review-notification", vars);
        }
    }
}
