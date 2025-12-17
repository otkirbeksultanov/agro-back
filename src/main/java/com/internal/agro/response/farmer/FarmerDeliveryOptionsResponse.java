package com.internal.agro.response.farmer;

import lombok.Data;

@Data
public class FarmerDeliveryOptionsResponse {
    private Boolean pickupFromFarm;
    private Boolean localCourier;
    private Boolean hubDelivery;
    private Boolean intercity;
    private Double maxDeliveryDistanceKm;
}

