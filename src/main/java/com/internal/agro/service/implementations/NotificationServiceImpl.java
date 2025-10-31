package com.internal.agro.service.implementations;

import com.internal.agro.dto.NotificationDto;
import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.entity.notification.Notification;
import com.internal.agro.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final SimpMessagingTemplate messagingTemplate;

    public void sendOrderNotification(FarmerProfile farmer, Notification notification) {
        NotificationDto dto = NotificationDto.builder()
                .title(notification.getTitle())
                .message(notification.getMessage())
                .build();

        messagingTemplate.convertAndSend("/topic/notifications/" + farmer.getId(), dto);
    }
}
