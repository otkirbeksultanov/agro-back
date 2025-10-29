package com.internal.agro.entity.notification;

import com.internal.agro.entity.farmer.FarmerProfile;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String message;
    private Boolean read = false;
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recipient_id")
    private FarmerProfile recipient;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
    }
}
