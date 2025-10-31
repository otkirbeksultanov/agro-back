package com.internal.agro.service;

import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.entity.notification.Notification;

public interface NotificationService {
    void sendOrderNotification(FarmerProfile farmer, Notification notification);
}
