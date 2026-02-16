package com.internal.agro.response.order;

import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryOptionResponse {
    private String type;        // LOCAL, EXPRESS, INTERCITY, PICKUP
    private String label;
    private String description;
    private Double price;
    private Boolean available;
}
