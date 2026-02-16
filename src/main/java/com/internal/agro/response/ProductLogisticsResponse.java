package com.internal.agro.response;

import com.internal.agro.entity.product.DeliveryType;
import lombok.*;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductLogisticsResponse {

    private Boolean isPerishable;

    private Integer shelfLife;

    private Integer storageTemperature;

    private Set<DeliveryType> deliveryTypes;
}

