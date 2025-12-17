package com.internal.agro.request.farmer;

import lombok.Data;

@Data
public class FarmerDeliveryOptionsRequest {
    private Boolean pickupFromFarm;
    private Boolean localCourier;
    private Boolean hubDelivery;
    private Boolean intercity;
    private Double maxDeliveryDistanceKm;
}

