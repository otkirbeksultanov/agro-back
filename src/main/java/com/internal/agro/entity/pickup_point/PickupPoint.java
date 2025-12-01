package com.internal.agro.entity.pickup_point;

import com.internal.agro.entity.Auditable;
import com.internal.agro.entity.order.Order;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pickup_points")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PickupPoint extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String address;
    private String city;
    private String region;
    private String postalCode;
    private Double latitude;
    private Double longitude;

    private String phone;
    private String email;

    private String description;
    private String workingHours;

    private String userId;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "pickup_point_id")
    private List<Order> orders = new ArrayList<>();

    @OneToMany(mappedBy = "pickupPoint", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<StorageZone> storageZones = new ArrayList<>();
}

