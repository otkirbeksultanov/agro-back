package com.internal.agro.repository;

import com.internal.agro.entity.notification.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.domain.Sort;
import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByRecipientId(Long recipientId, Sort sort);
    List<Notification> findAllByRecipientIdAndReadFalse(Long recipientId);
}
