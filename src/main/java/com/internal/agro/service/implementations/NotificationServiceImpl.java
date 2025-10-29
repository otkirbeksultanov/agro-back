package com.internal.agro.service.implementations;

import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final SimpMessagingTemplate messagingTemplate;

    @Override
    public void sendOrderNotification(FarmerProfile farmer, String message) {
        messagingTemplate.convertAndSend("/topic/notifications/" + farmer.getId(), message);
    }
}
