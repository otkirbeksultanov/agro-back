package com.internal.agro.service;

import com.internal.agro.entity.farmer.FarmerProfile;

public interface NotificationService {
    void sendOrderNotification(FarmerProfile farmer, String message);
}
