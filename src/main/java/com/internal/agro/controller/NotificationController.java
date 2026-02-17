package com.internal.agro.controller;

import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.entity.notification.Notification;
import com.internal.agro.repository.NotificationRepository;
import com.internal.agro.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationRepository notificationRepository;
    private final SecurityUtils securityUtils;

    @GetMapping
    public List<Notification> getMyNotifications() {
        FarmerProfile farmer = securityUtils.getCurrentFarmer();
        return notificationRepository.findByRecipientId(farmer.getId(), Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    @PostMapping("/{id}/read")
    public void markAsRead(@PathVariable Long id) {
        notificationRepository.findById(id).ifPresent(n -> {
            n.setRead(true);
            notificationRepository.save(n);
        });
    }

    @PostMapping("/read-all")
    public void markAllAsRead() {
        FarmerProfile farmer = securityUtils.getCurrentFarmer();
        List<Notification> unread = notificationRepository.findAllByRecipientIdAndReadFalse(farmer.getId());
        unread.forEach(n -> n.setRead(true));
        notificationRepository.saveAll(unread);
    }
}
