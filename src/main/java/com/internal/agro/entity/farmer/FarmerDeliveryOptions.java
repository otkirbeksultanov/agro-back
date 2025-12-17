package com.internal.agro.entity.farmer;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FarmerDeliveryOptions {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    private FarmerProfile farmer;

    private Boolean pickupFromFarm;
    private Boolean localCourier;
    private Boolean hubDelivery;
    private Boolean intercity;
    private Double maxDeliveryDistanceKm;
}

