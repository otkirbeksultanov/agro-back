package com.internal.agro.entity.pickup_point;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "storage_zones")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StorageZone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private Double temperature;
    private Integer capacity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pickup_point_id")
    private PickupPoint pickupPoint;
}
