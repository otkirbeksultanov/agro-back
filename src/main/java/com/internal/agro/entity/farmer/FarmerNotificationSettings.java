package com.internal.agro.entity.farmer;

import com.internal.agro.entity.farmer.settings.NotificationChannel;
import com.internal.agro.entity.farmer.settings.NotificationEvent;
import jakarta.persistence.*;
import lombok.*;

import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FarmerNotificationSettings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    private FarmerProfile farmer;

    @ElementCollection(fetch = FetchType.EAGER)
    @Enumerated(EnumType.STRING)
    private Set<NotificationEvent> events;

    @ElementCollection(fetch = FetchType.EAGER)
    @Enumerated(EnumType.STRING)
    private Set<NotificationChannel> channels;
}
