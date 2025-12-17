package com.internal.agro.request.farmer;

import com.internal.agro.entity.farmer.settings.NotificationChannel;
import com.internal.agro.entity.farmer.settings.NotificationEvent;
import lombok.Data;

import java.util.Set;

@Data
public class FarmerNotificationSettingsRequest {
    private Set<NotificationEvent> events;
    private Set<NotificationChannel> channels;
}

