package com.internal.agro.response.order;

import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartDeliveryInfoResponse {
    private Long farmerId;
    private String farmerName;
    private String farmerCity;
    private Double distanceKm;
    private Boolean hasPerishable;
    private List<DeliveryOptionResponse> deliveryOptions;
    private List<String> perishableWarnings;
}
