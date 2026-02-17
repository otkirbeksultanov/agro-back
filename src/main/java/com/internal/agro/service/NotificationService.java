package com.internal.agro.service;

import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.entity.notification.Notification;
import com.internal.agro.entity.product.Product;

public interface NotificationService {
    void sendOrderNotification(FarmerProfile farmer, Notification notification);
    void sendNewOrderNotification(FarmerProfile farmer, Long orderId, Double amount);
    void sendLowStockNotification(FarmerProfile farmer, Product product);
    void sendNewReviewNotification(FarmerProfile farmer, Product product, Integer rating, String comment);

}
